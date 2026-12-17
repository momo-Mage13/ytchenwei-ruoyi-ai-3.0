package org.ruoyi.chat.service.teaching;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.BufferedSource;
import org.ruoyi.chat.config.TeachingQaProperties;
import org.ruoyi.chat.domain.bo.TeachingQaAskBo;
import org.ruoyi.chat.domain.teaching.TeachingQaMessage;
import org.ruoyi.chat.domain.teaching.TeachingQaSession;
import org.ruoyi.chat.domain.vo.TeachingQaAnswerVo;
import org.ruoyi.chat.domain.vo.TeachingQaMessageVo;
import org.ruoyi.chat.domain.vo.TeachingQaSessionVo;
import org.ruoyi.chat.mapper.TeachingQaMessageMapper;
import org.ruoyi.chat.mapper.TeachingQaSessionMapper;
import org.ruoyi.common.chat.entity.chat.ChatChoice;
import org.ruoyi.common.chat.entity.chat.ChatCompletion;
import org.ruoyi.common.chat.entity.chat.ChatCompletionResponse;
import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.openai.OpenAiClient;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.domain.KnowledgeFragment;
import org.ruoyi.domain.bo.QueryVectorBo;
import org.ruoyi.domain.vo.ChatModelVo;
import org.ruoyi.domain.vo.KnowledgeInfoVo;
import org.ruoyi.mapper.KnowledgeFragmentMapper;
import org.ruoyi.service.IChatModelService;
import org.ruoyi.service.IKnowledgeInfoService;
import org.ruoyi.service.VectorStoreService;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 教学问答服务：检索知识库 + 调用 DeepSeek 生成答案。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeachingQaService {

    private static final MediaType JSON_MEDIA = MediaType.parse("application/json; charset=utf-8");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final OkHttpClient streamingClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    private final IKnowledgeInfoService knowledgeInfoService;
    private final IChatModelService chatModelService;
    private final VectorStoreService vectorStoreService;
    private final TeachingQaProperties teachingQaProperties;
    private final KnowledgeFragmentMapper knowledgeFragmentMapper;
    private final TeachingQaSessionMapper sessionMapper;
    private final TeachingQaMessageMapper messageMapper;

    public TeachingQaAnswerVo ask(TeachingQaAskBo bo) {
        Long knowledgePk;
        try {
            knowledgePk = Long.valueOf(bo.getKnowledgeId());
        } catch (Exception ex) {
            throw new IllegalArgumentException("知识库ID格式不正确");
        }

        KnowledgeInfoVo knowledgeInfo = knowledgeInfoService.queryById(knowledgePk);
        if (knowledgeInfo == null) {
            throw new IllegalArgumentException("知识库不存在");
        }

        List<String> references = queryReferences(bo, knowledgeInfo);
        Long sessionId = ensureSession(bo, knowledgeInfo);
        saveMessage(sessionId, "user", bo.getQuestion(), null);
        String answer = callDeepSeek(bo.getQuestion(), references, knowledgeInfo.getSystemPrompt());
        saveMessage(sessionId, "assistant", answer, references);

        TeachingQaAnswerVo vo = new TeachingQaAnswerVo();
        vo.setAnswer(answer);
        vo.setReferences(references);
        vo.setSessionId(sessionId);
        return vo;
    }

    private List<String> queryReferences(TeachingQaAskBo bo, KnowledgeInfoVo knowledgeInfo) {
        if (teachingQaProperties.isLocalRetrievalOnly()) {
            return queryReferencesFromLocalFragments(bo, knowledgeInfo);
        }

        ChatModelVo embeddingModel = chatModelService.selectModelByName(knowledgeInfo.getEmbeddingModelName());
        if (embeddingModel == null) {
            embeddingModel = chatModelService.selectModelByCategoryWithHighestPriority("vector");
        }
        if (embeddingModel == null) {
            return queryReferencesFromLocalFragments(bo, knowledgeInfo);
        }

        Integer maxResults = bo.getTopK();
        if (maxResults == null || maxResults <= 0) {
            maxResults = knowledgeInfo.getRetrieveLimit() == null || knowledgeInfo.getRetrieveLimit() <= 0
                    ? 5
                    : knowledgeInfo.getRetrieveLimit();
        }

        QueryVectorBo query = new QueryVectorBo();
        query.setQuery(bo.getQuestion());
        // 向量集合以数字 id 命名（见 saveOne 的 createSchema），此处必须用数字 id 而非 varchar kid
        query.setKid(String.valueOf(knowledgeInfo.getId()));
        query.setApiKey(embeddingModel.getApiKey());
        query.setBaseUrl(embeddingModel.getApiHost());
        query.setVectorModelName(knowledgeInfo.getVectorModelName());
        query.setEmbeddingModelName(StringUtils.isBlank(knowledgeInfo.getEmbeddingModelName())
                ? embeddingModel.getModelName()
                : knowledgeInfo.getEmbeddingModelName());
        query.setMaxResults(maxResults);

        try {
            List<String> nearest = vectorStoreService.getQueryVector(query);
            if (nearest != null && !nearest.isEmpty()) {
                return nearest;
            }
        } catch (Exception ex) {
            log.warn("向量检索失败，回退本地检索: {}", ex.getMessage());
        }
        return queryReferencesFromLocalFragments(bo, knowledgeInfo);
    }

    private List<String> queryReferencesFromLocalFragments(TeachingQaAskBo bo, KnowledgeInfoVo knowledgeInfo) {
        Integer maxResults = bo.getTopK();
        if (maxResults == null || maxResults <= 0) {
            maxResults = knowledgeInfo.getRetrieveLimit() == null || knowledgeInfo.getRetrieveLimit() <= 0
                    ? 5
                    : knowledgeInfo.getRetrieveLimit();
        }

        List<KnowledgeFragment> fragments = knowledgeFragmentMapper.selectList(
                Wrappers.<KnowledgeFragment>lambdaQuery()
                        // 兼容两种键：旧种子数据用 varchar kid，页面上传的文档用数字 id 字符串
                        .in(KnowledgeFragment::getKid,
                                Arrays.asList(String.valueOf(knowledgeInfo.getId()), knowledgeInfo.getKid()))
                        .isNotNull(KnowledgeFragment::getContent)
                        .orderByAsc(KnowledgeFragment::getIdx)
                        .last("limit 1200")
        );
        if (fragments == null || fragments.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> keywords = extractKeywords(bo.getQuestion());
        return fragments.stream()
                .map(fragment -> Map.entry(fragment.getContent(), score(fragment.getContent(), keywords)))
                .filter(entry -> entry.getValue() > 0)
                .sorted(Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue).reversed())
                .limit(maxResults)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private List<String> extractKeywords(String text) {
        if (StringUtils.isBlank(text)) {
            return Collections.emptyList();
        }
        String[] parts = text.toLowerCase()
                .replaceAll("[^\\p{L}\\p{Nd}]+", " ")
                .trim()
                .split("\\s+");
        Set<String> set = new LinkedHashSet<>();
        for (String part : parts) {
            if (part.length() >= 2) {
                set.add(part);
            }
        }
        return new ArrayList<>(set);
    }

    private int score(String content, List<String> keywords) {
        if (StringUtils.isBlank(content) || keywords == null || keywords.isEmpty()) {
            return 0;
        }
        String lower = content.toLowerCase();
        int sum = 0;
        for (String keyword : keywords) {
            if (lower.contains(keyword)) {
                sum++;
            }
        }
        return sum;
    }

    private String callDeepSeek(String question, List<String> references, String customSystemPrompt) {
        String apiKey = resolveApiKey();
        String apiHost = normalizeHost(teachingQaProperties.getDeepseekApiHost());

        String systemPrompt = StringUtils.isNotBlank(customSystemPrompt)
                ? customSystemPrompt
                : "你是教学助教。请优先依据提供的参考资料回答问题；若资料不足，请基于你的通用知识给出明确、可执行的回答，不要只回复未找到相关信息。";

        StringBuilder contextBuilder = new StringBuilder();
        if (CollUtil.isNotEmpty(references)) {
            for (int i = 0; i < references.size(); i++) {
                contextBuilder.append("[参考").append(i + 1).append("] ").append(references.get(i)).append("\n");
            }
        }

        List<Message> messages = new ArrayList<>();
        messages.add(Message.builder().role(Message.Role.SYSTEM).content(systemPrompt).build());
        messages.add(Message.builder()
                .role(Message.Role.USER)
                .content("参考资料：\n" + contextBuilder + "\n问题：\n" + question)
                .build());

        OpenAiClient client = OpenAiClient.builder()
                .apiHost(apiHost)
                .apiKey(Collections.singletonList(apiKey))
                .build();

        ChatCompletion completion = ChatCompletion.builder()
                .model(teachingQaProperties.getDeepseekModel())
                .temperature(0.2)
                .messages(messages)
                .build();

        ChatCompletionResponse response = client.chatCompletion(completion);
        if (response == null || CollUtil.isEmpty(response.getChoices())) {
            return "未获取到模型回答，请稍后重试。";
        }

        ChatChoice first = response.getChoices().get(0);
        if (first.getMessage() == null || first.getMessage().getContent() == null) {
            return "未获取到模型回答，请稍后重试。";
        }
        return String.valueOf(first.getMessage().getContent());
    }

    private String resolveApiKey() {
        String key = teachingQaProperties.getDeepseekApiKey();
        if (StringUtils.isBlank(key)) {
            key = System.getenv("DEEPSEEK_API_KEY");
        }
        if (StringUtils.isBlank(key)) {
            throw new IllegalStateException("未配置DeepSeek API Key，请设置 teaching.qa.deepseek-api-key 或环境变量 DEEPSEEK_API_KEY");
        }
        return key;
    }

    private String normalizeHost(String host) {
        String value = StringUtils.isBlank(host) ? "https://api.deepseek.com/" : host;
        return value.endsWith("/") ? value : value + "/";
    }

    /**
     * 流式答疑：复用现有RAG结果，按块推送给前端。
     */
    public SseEmitter streamAsk(TeachingQaAskBo bo) {
        SseEmitter emitter = new SseEmitter(0L);

        CompletableFuture.runAsync(() -> {
            try {
                emitter.send(SseEmitter.event().name("[START]").data("ok"));

                // 先完成RAG检索，再把上下文交给DeepSeek做真实流式生成。
                Long knowledgePk = Long.valueOf(bo.getKnowledgeId());
                KnowledgeInfoVo knowledgeInfo = knowledgeInfoService.queryById(knowledgePk);
                if (knowledgeInfo == null) {
                    throw new IllegalArgumentException("知识库不存在");
                }
                List<String> references = queryReferences(bo, knowledgeInfo);
                Long sessionId = ensureSession(bo, knowledgeInfo);
                saveMessage(sessionId, "user", bo.getQuestion(), null);
                String answer = streamDeepSeekAnswer(bo.getQuestion(), references, knowledgeInfo.getSystemPrompt(), emitter);
                saveMessage(sessionId, "assistant", answer, references);

                Map<String, Object> donePayload = new HashMap<>();
                donePayload.put("answer", answer);
                donePayload.put("references", references == null ? Collections.emptyList() : references);
                donePayload.put("sessionId", sessionId);
                emitter.send(SseEmitter.event().name("[DONE]").data(OBJECT_MAPPER.writeValueAsString(donePayload)));
                emitter.complete();
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().name("[ERROR]").data(e.getMessage()));
                } catch (IOException ignore) {
                    // ignore
                }
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    private String streamDeepSeekAnswer(String question, List<String> references, String customSystemPrompt, SseEmitter emitter) throws IOException {
        String apiKey = resolveApiKey();
        String endpoint = buildStreamingEndpoint(normalizeHost(teachingQaProperties.getDeepseekApiHost()));

        String systemPrompt = StringUtils.isNotBlank(customSystemPrompt)
                ? customSystemPrompt
                : "你是教学助教。请优先依据提供的参考资料回答问题；若资料不足，请基于你的通用知识给出明确、可执行的回答，不要只回复未找到相关信息。";

        StringBuilder contextBuilder = new StringBuilder();
        if (CollUtil.isNotEmpty(references)) {
            for (int i = 0; i < references.size(); i++) {
                contextBuilder.append("[参考").append(i + 1).append("] ").append(references.get(i)).append("\n");
            }
        }

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", "参考资料：\n" + contextBuilder + "\n问题：\n" + question));

        Map<String, Object> payload = new HashMap<>();
        payload.put("model", teachingQaProperties.getDeepseekModel());
        payload.put("stream", true);
        payload.put("temperature", 0.2);
        payload.put("messages", messages);

        Request request = new Request.Builder()
                .url(endpoint)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(OBJECT_MAPPER.writeValueAsBytes(payload), JSON_MEDIA))
                .build();

        StringBuilder answerBuilder = new StringBuilder();
        try (Response response = streamingClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("DeepSeek流式调用失败: HTTP " + response.code());
            }

            ResponseBody body = response.body();
            BufferedSource source = body.source();
            while (!source.exhausted()) {
                String line = source.readUtf8Line();
                if (line == null || !line.startsWith("data:")) {
                    continue;
                }
                String data = line.substring(5).trim();
                if ("[DONE]".equals(data)) {
                    break;
                }
                if (data.isEmpty()) {
                    continue;
                }

                JsonNode root = OBJECT_MAPPER.readTree(data.getBytes(StandardCharsets.UTF_8));
                JsonNode delta = root.path("choices").path(0).path("delta");
                String chunk = delta.path("content").asText("");
                if (StringUtils.isNotBlank(chunk)) {
                    answerBuilder.append(chunk);
                    emitter.send(SseEmitter.event().data(chunk));
                }
            }
        }
        return answerBuilder.toString();
    }

    private String buildStreamingEndpoint(String apiHost) {
        if (apiHost.endsWith("/chat/completions")) {
            return apiHost;
        }
        if (apiHost.endsWith("/v1")) {
            return apiHost + "/chat/completions";
        }
        if (apiHost.endsWith("/")) {
            return apiHost + "v1/chat/completions";
        }
        return apiHost + "/v1/chat/completions";
    }

    public List<TeachingQaSessionVo> listSessions(String knowledgeId) {
        TeachingQaSession query = new TeachingQaSession();
        query.setUserId(LoginHelper.getUserId());
        if (StringUtils.isNotBlank(knowledgeId)) {
            query.setKnowledgeId(Long.valueOf(knowledgeId));
        }
        List<TeachingQaSession> sessions = sessionMapper.selectList(
                Wrappers.<TeachingQaSession>lambdaQuery()
                        .eq(TeachingQaSession::getUserId, query.getUserId())
                        .eq(query.getKnowledgeId() != null, TeachingQaSession::getKnowledgeId, query.getKnowledgeId())
                        .orderByDesc(TeachingQaSession::getUpdateTime)
                        .orderByDesc(TeachingQaSession::getId));
        return sessions.stream().map(s -> {
            TeachingQaSessionVo vo = new TeachingQaSessionVo();
            vo.setId(s.getId());
            vo.setTitle(s.getTitle());
            vo.setKnowledgeId(String.valueOf(s.getKnowledgeId()));
            vo.setUpdateTime(s.getUpdateTime());
            return vo;
        }).collect(Collectors.toList());
    }

    public List<TeachingQaMessageVo> listSessionMessages(Long sessionId) {
        requireSessionOwner(sessionId);
        List<TeachingQaMessage> messages = messageMapper.selectList(
                Wrappers.<TeachingQaMessage>lambdaQuery()
                        .eq(TeachingQaMessage::getSessionId, sessionId)
                        .orderByAsc(TeachingQaMessage::getId));
        return messages.stream().map(m -> {
            TeachingQaMessageVo vo = new TeachingQaMessageVo();
            vo.setId(m.getId());
            vo.setSessionId(m.getSessionId());
            vo.setRole(m.getRole());
            vo.setContent(m.getContent());
            if (StringUtils.isNotBlank(m.getReferencesJson())) {
                try {
                    vo.setReferences(OBJECT_MAPPER.readValue(m.getReferencesJson(), new TypeReference<List<String>>() {}));
                } catch (Exception ignore) {
                    vo.setReferences(Collections.emptyList());
                }
            } else {
                vo.setReferences(Collections.emptyList());
            }
            vo.setCreateTime(m.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
    }

    private Long ensureSession(TeachingQaAskBo bo, KnowledgeInfoVo knowledgeInfo) {
        if (bo.getSessionId() != null && bo.getSessionId() > 0) {
            TeachingQaSession update = new TeachingQaSession();
            update.setId(bo.getSessionId());
            update.setUpdateTime(new java.util.Date());
            int updated = sessionMapper.update(update,
                    Wrappers.<TeachingQaSession>lambdaUpdate()
                            .eq(TeachingQaSession::getId, bo.getSessionId())
                            .eq(TeachingQaSession::getUserId, LoginHelper.getUserId()));
            if (updated == 0) {
                throw new ServiceException("会话不存在或无权访问");
            }
            return bo.getSessionId();
        }

        TeachingQaSession session = new TeachingQaSession();
        session.setUserId(LoginHelper.getUserId());
        session.setKnowledgeId(Long.valueOf(knowledgeInfo.getId()));
        session.setTitle(StringUtils.substring(bo.getQuestion(), 0, 30));
        sessionMapper.insert(session);
        bo.setSessionId(session.getId());
        return session.getId();
    }

    private void requireSessionOwner(Long sessionId) {
        if (sessionId == null || sessionId <= 0) {
            throw new ServiceException("会话ID不正确");
        }
        Long count = sessionMapper.selectCount(
                Wrappers.<TeachingQaSession>lambdaQuery()
                        .eq(TeachingQaSession::getId, sessionId)
                        .eq(TeachingQaSession::getUserId, LoginHelper.getUserId()));
        if (count == null || count == 0) {
            throw new ServiceException("会话不存在或无权访问");
        }
    }

    private void saveMessage(Long sessionId, String role, String content, List<String> references) {
        String referencesJson = null;
        if (references != null && !references.isEmpty()) {
            try {
                referencesJson = OBJECT_MAPPER.writeValueAsString(references);
            } catch (Exception ignore) {
                referencesJson = null;
            }
        }

        TeachingQaMessage message = new TeachingQaMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        message.setReferencesJson(referencesJson);
        messageMapper.insert(message);

        TeachingQaSession touch = new TeachingQaSession();
        touch.setId(sessionId);
        touch.setUpdateTime(new java.util.Date());
        sessionMapper.updateById(touch);
    }
}
