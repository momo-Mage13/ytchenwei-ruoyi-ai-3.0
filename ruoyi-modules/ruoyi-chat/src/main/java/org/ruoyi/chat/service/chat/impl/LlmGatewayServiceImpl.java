package org.ruoyi.chat.service.chat.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.chat.factory.ChatServiceFactory;
import org.ruoyi.chat.service.chat.IChatService;
import org.ruoyi.chat.util.SseErrorAware;
import org.ruoyi.common.chat.request.ChatRequest;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.domain.vo.ChatModelVo;
import org.ruoyi.service.IChatModelService;
import org.ruoyi.service.ILlmGatewayService;
import org.ruoyi.service.LlmStreamListener;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 统一 LLM 网关实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LlmGatewayServiceImpl implements ILlmGatewayService {

    private static final long DEFAULT_TIMEOUT_MILLIS = 120_000L;

    private final ChatServiceFactory chatServiceFactory;
    private final IChatModelService chatModelService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void stream(ChatRequest chatRequest, LlmStreamListener streamListener) {
        Objects.requireNonNull(chatRequest, "chatRequest must not be null");
        Objects.requireNonNull(streamListener, "streamListener must not be null");

        if (StringUtils.isBlank(chatRequest.getModel())) {
            throw new IllegalArgumentException("chatRequest.model must not be blank");
        }
        if (chatRequest.getMessages() == null || chatRequest.getMessages().isEmpty()) {
            throw new IllegalArgumentException("chatRequest.messages must not be empty");
        }

        ChatModelVo chatModelVo = chatModelService.selectModelByName(chatRequest.getModel());
        if (chatModelVo == null) {
            throw new IllegalArgumentException("model not found: " + chatRequest.getModel());
        }

        chatRequest.setModel(chatModelVo.getModelName());
        IChatService chatService = chatServiceFactory.getOriginalService(chatModelVo.getCategory());

        streamListener.onStart(chatModelVo.getModelName(), chatModelVo.getCategory());
        streamListener.onTrace("route", "model=" + chatModelVo.getModelName() + ", category=" + chatModelVo.getCategory());

        BridgeSseEmitter emitter = new BridgeSseEmitter(streamListener, objectMapper);
        try {
            chatService.chat(chatRequest, emitter);
        } catch (Exception e) {
            log.error("LLM gateway stream failed: {}", e.getMessage(), e);
            emitter.completeWithError(e);
        }
    }

    @Override
    public String invoke(ChatRequest chatRequest) {
        return invoke(chatRequest, DEFAULT_TIMEOUT_MILLIS);
    }

    @Override
    public String invoke(ChatRequest chatRequest, long timeoutMillis) {
        BlockingStreamListener listener = new BlockingStreamListener();
        stream(chatRequest, listener);
        return listener.await(timeoutMillis);
    }

    private static final class BlockingStreamListener implements LlmStreamListener {

        private final CountDownLatch done = new CountDownLatch(1);
        private final StringBuilder chunkBuffer = new StringBuilder();
        private final AtomicReference<String> fullText = new AtomicReference<>("");
        private final AtomicReference<Throwable> error = new AtomicReference<>();
        private final AtomicReference<String> errorMessage = new AtomicReference<>();

        @Override
        public synchronized void onChunk(String chunk) {
            chunkBuffer.append(chunk);
        }

        @Override
        public void onComplete(String fullText) {
            this.fullText.set(fullText);
            done.countDown();
        }

        @Override
        public void onError(String errorMessage, Throwable throwable) {
            this.errorMessage.set(errorMessage);
            this.error.set(throwable);
            done.countDown();
        }

        public String await(long timeoutMillis) {
            try {
                boolean completed = done.await(timeoutMillis, TimeUnit.MILLISECONDS);
                if (!completed) {
                    throw new IllegalStateException("LLM invoke timeout, timeoutMillis=" + timeoutMillis);
                }
                Throwable throwable = error.get();
                if (throwable != null) {
                    throw new IllegalStateException(errorMessage.get(), throwable);
                }
                String full = fullText.get();
                if (StringUtils.isNotBlank(full)) {
                    return full;
                }
                return chunkBuffer.toString();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("LLM invoke interrupted", e);
            }
        }
    }

    private static final class BridgeSseEmitter extends SseEmitter implements SseErrorAware {

        private final LlmStreamListener streamListener;
        private final ObjectMapper objectMapper;
        private final StringBuilder fullText = new StringBuilder();
        private final AtomicBoolean finished = new AtomicBoolean(false);

        private BridgeSseEmitter(LlmStreamListener streamListener, ObjectMapper objectMapper) {
            super(0L);
            this.streamListener = streamListener;
            this.objectMapper = objectMapper;
        }

        @Override
        public synchronized void send(Object object) throws IOException {
            appendChunk(object);
        }

        @Override
        public synchronized void send(Object object, MediaType mediaType) throws IOException {
            appendChunk(object);
        }

        @Override
        public synchronized void send(SseEventBuilder builder) throws IOException {
            appendChunk(builder);
        }

        @Override
        public void complete() {
            if (finished.compareAndSet(false, true)) {
                String text = fullText.toString();
                streamListener.onTrace("complete", "size=" + text.length());
                streamListener.onComplete(text);
            }
        }

        @Override
        public void completeWithError(Throwable ex) {
            if (finished.compareAndSet(false, true)) {
                String msg = ex == null ? "unknown error" : ex.getMessage();
                streamListener.onError(msg, ex);
            }
        }

        @Override
        public void onErrorEvent(String errorMessage) {
            if (finished.compareAndSet(false, true)) {
                streamListener.onError(errorMessage, null);
            }
        }

        private void appendChunk(Object payload) {
            if (finished.get()) {
                return;
            }
            String rawText = payloadToText(payload);
            if (StringUtils.isBlank(rawText)) {
                return;
            }
            String chunk = extractChunk(rawText);
            if (StringUtils.isBlank(chunk)) {
                return;
            }
            fullText.append(chunk);
            streamListener.onChunk(chunk);
        }

        private String payloadToText(Object payload) {
            if (payload == null) {
                return null;
            }
            if (payload instanceof byte[] bytes) {
                return new String(bytes, StandardCharsets.UTF_8);
            }
            return payload.toString();
        }

        private String extractChunk(String text) {
            if ("[DONE]".equals(text)) {
                return null;
            }
            String trimmed = text.trim();
            if (!(trimmed.startsWith("{") && trimmed.endsWith("}"))) {
                return text;
            }
            try {
                JsonNode root = objectMapper.readTree(trimmed);
                JsonNode choices = root.path("choices");
                if (choices.isArray() && !choices.isEmpty()) {
                    JsonNode first = choices.get(0);
                    JsonNode delta = first.path("delta");
                    if (!delta.isMissingNode()) {
                        JsonNode content = delta.get("content");
                        if (content != null && !content.isNull()) {
                            return content.asText();
                        }
                        JsonNode reasoning = delta.get("reasoning_content");
                        if (reasoning != null && !reasoning.isNull()) {
                            return reasoning.asText();
                        }
                    }
                    JsonNode message = first.path("message");
                    JsonNode msgContent = message.get("content");
                    if (msgContent != null && !msgContent.isNull()) {
                        return msgContent.asText();
                    }
                }
            } catch (Exception ignore) {
                return text;
            }
            return text;
        }
    }
}

