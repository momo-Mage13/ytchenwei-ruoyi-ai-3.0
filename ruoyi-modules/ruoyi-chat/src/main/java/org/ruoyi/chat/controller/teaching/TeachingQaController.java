package org.ruoyi.chat.controller.teaching;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ruoyi.chat.domain.bo.TeachingQaAskBo;
import org.ruoyi.chat.domain.vo.TeachingQaAnswerVo;
import org.ruoyi.chat.domain.vo.TeachingQaMessageVo;
import org.ruoyi.chat.domain.vo.TeachingQaSessionVo;
import org.ruoyi.chat.service.teaching.TeachingQaService;
import org.ruoyi.common.core.domain.R;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 教学管理-智能答疑。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/teaching/qa")
public class TeachingQaController {

    private final TeachingQaService teachingQaService;

    @SaCheckPermission("teaching:qa:ask")
    @PostMapping("/ask")
    public R<TeachingQaAnswerVo> ask(@Valid @RequestBody TeachingQaAskBo bo) {
        return R.ok(teachingQaService.ask(bo));
    }

    @SaCheckPermission("teaching:qa:ask")
    @PostMapping(value = "/ask/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter askStream(@Valid @RequestBody TeachingQaAskBo bo) {
        return teachingQaService.streamAsk(bo);
    }

    @SaCheckPermission("teaching:qa:ask")
    @GetMapping("/session/list")
    public R<List<TeachingQaSessionVo>> sessionList(@RequestParam(required = false) String knowledgeId) {
        return R.ok(teachingQaService.listSessions(knowledgeId));
    }

    @SaCheckPermission("teaching:qa:ask")
    @GetMapping("/session/messages")
    public R<List<TeachingQaMessageVo>> sessionMessages(@RequestParam Long sessionId) {
        return R.ok(teachingQaService.listSessionMessages(sessionId));
    }
}
