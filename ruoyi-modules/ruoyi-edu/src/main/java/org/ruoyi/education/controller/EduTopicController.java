package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduTopicBo;
import org.ruoyi.education.domain.bo.EduTopicReplyBo;
import org.ruoyi.education.domain.vo.EduTopicReplyVo;
import org.ruoyi.education.domain.vo.EduTopicVo;
import org.ruoyi.education.service.IEduTopicService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程研讨与互助答疑
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/topic")
public class EduTopicController {

    private final IEduTopicService topicService;

    /**
     * 议题列表
     */
    @SaCheckPermission("education:topic:list")
    @GetMapping("/list")
    public TableDataInfo<EduTopicVo> list(@RequestParam(required = false) Long courseId,
                                           @RequestParam(required = false) Integer status,
                                           PageQuery pageQuery) {
        return topicService.queryPageList(courseId, status, pageQuery);
    }

    /**
     * 我提出的议题
     */
    @SaCheckPermission("education:topic:list")
    @GetMapping("/my")
    public TableDataInfo<EduTopicVo> my(PageQuery pageQuery) {
        return topicService.myPage(pageQuery);
    }

    /**
     * 回复列表
     */
    @SaCheckPermission("education:topic:list")
    @GetMapping("/replies/{topicId}")
    public R<List<EduTopicReplyVo>> replies(@NotNull(message = "议题ID不能为空") @PathVariable Long topicId) {
        return R.ok(topicService.replies(topicId));
    }

    /**
     * 发起议题
     */
    @SaCheckPermission("education:topic:add")
    @Log(title = "研讨议题", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated @RequestBody EduTopicBo bo) {
        return topicService.add(bo) ? R.ok() : R.fail();
    }

    /**
     * 回复议题
     */
    @SaCheckPermission("education:topic:reply")
    @Log(title = "研讨回复", businessType = BusinessType.INSERT)
    @PostMapping("/reply")
    public R<Void> reply(@Validated @RequestBody EduTopicReplyBo bo) {
        return topicService.reply(bo) ? R.ok() : R.fail();
    }

    /**
     * 教师采纳回复
     */
    @SaCheckPermission("education:topic:adopt")
    @Log(title = "研讨答疑", businessType = BusinessType.UPDATE)
    @PutMapping("/adopt/{replyId}")
    public R<Void> adopt(@NotNull(message = "回复ID不能为空") @PathVariable Long replyId) {
        return topicService.adopt(replyId) ? R.ok() : R.fail();
    }

    /**
     * 教师关闭议题
     */
    @SaCheckPermission("education:topic:adopt")
    @Log(title = "研讨答疑", businessType = BusinessType.UPDATE)
    @PutMapping("/close/{topicId}")
    public R<Void> close(@NotNull(message = "议题ID不能为空") @PathVariable Long topicId) {
        return topicService.close(topicId) ? R.ok() : R.fail();
    }

    /**
     * 删除议题
     */
    @SaCheckPermission("education:topic:remove")
    @Log(title = "研讨议题", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return topicService.deleteByIds(List.of(ids)) ? R.ok() : R.fail();
    }
}
