package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduQuizBo;
import org.ruoyi.education.domain.bo.EduQuizSubmitBo;
import org.ruoyi.education.domain.vo.EduQuizVo;
import org.ruoyi.education.service.IEduQuizService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 随堂测验（教师发布与统计 + 学生作答）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/quiz")
public class EduQuizController {

    private final IEduQuizService quizService;

    // ================= 教师端 =================

    /**
     * 测验列表
     */
    @SaCheckPermission("education:quiz:list")
    @GetMapping("/list")
    public TableDataInfo<EduQuizVo> list(EduQuizBo bo, PageQuery pageQuery) {
        return quizService.queryPageList(bo, pageQuery);
    }

    /**
     * 测验详情（含题目）
     */
    @SaCheckPermission("education:quiz:list")
    @GetMapping("/{quizId}")
    public R<Map<String, Object>> detail(@NotNull(message = "测验ID不能为空") @PathVariable Long quizId) {
        return R.ok(quizService.detail(quizId));
    }

    /**
     * 新增测验
     */
    @SaCheckPermission("education:quiz:add")
    @Log(title = "随堂测验", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduQuizBo bo) {
        return quizService.insertByBo(bo) ? R.ok() : R.fail();
    }

    /**
     * 修改测验
     */
    @SaCheckPermission("education:quiz:edit")
    @Log(title = "随堂测验", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduQuizBo bo) {
        return quizService.updateByBo(bo) ? R.ok() : R.fail();
    }

    /**
     * 删除测验
     */
    @SaCheckPermission("education:quiz:remove")
    @Log(title = "随堂测验", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return quizService.deleteByIds(List.of(ids)) ? R.ok() : R.fail();
    }

    /**
     * 发布测验
     */
    @SaCheckPermission("education:quiz:publish")
    @Log(title = "随堂测验", businessType = BusinessType.UPDATE)
    @PutMapping("/publish/{quizId}")
    public R<Void> publish(@NotNull(message = "测验ID不能为空") @PathVariable Long quizId) {
        return quizService.publish(quizId) ? R.ok() : R.fail();
    }

    /**
     * 结束测验
     */
    @SaCheckPermission("education:quiz:publish")
    @Log(title = "随堂测验", businessType = BusinessType.UPDATE)
    @PutMapping("/finish/{quizId}")
    public R<Void> finish(@NotNull(message = "测验ID不能为空") @PathVariable Long quizId) {
        return quizService.finish(quizId) ? R.ok() : R.fail();
    }

    /**
     * 测验统计
     */
    @SaCheckPermission("education:quiz:list")
    @GetMapping("/stats/{quizId}")
    public R<Map<String, Object>> stats(@NotNull(message = "测验ID不能为空") @PathVariable Long quizId) {
        return R.ok(quizService.stats(quizId));
    }

    // ================= 学生端 =================

    /**
     * 我的测验（在修课程已发布的）
     */
    @SaCheckPermission("education:quiz:answer")
    @GetMapping("/my")
    public TableDataInfo<EduQuizVo> my(@RequestParam(required = false) Long courseId, PageQuery pageQuery) {
        return quizService.myPage(courseId, pageQuery);
    }

    /**
     * 提交作答
     */
    @SaCheckPermission("education:quiz:answer")
    @Log(title = "随堂测验作答", businessType = BusinessType.INSERT)
    @PostMapping("/submit")
    public R<Map<String, Object>> submit(@Validated @RequestBody EduQuizSubmitBo bo) {
        return R.ok(quizService.submit(bo));
    }
}
