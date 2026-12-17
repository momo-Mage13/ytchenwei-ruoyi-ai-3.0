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
import org.ruoyi.education.domain.bo.EduCodeSubmitBo;
import org.ruoyi.education.domain.bo.EduHomeworkBo;
import org.ruoyi.education.domain.bo.EduReviewBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.domain.vo.EduHomeworkVo;
import org.ruoyi.education.service.IEduHomeworkService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 编程作业（教师管理 + 学生提交）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/homework")
public class EduHomeworkController {

    private final IEduHomeworkService homeworkService;

    // ---------------- 教师端 ----------------

    @SaCheckPermission("education:homework:list")
    @GetMapping("/list")
    public TableDataInfo<EduHomeworkVo> list(EduHomeworkBo bo, PageQuery pageQuery) {
        return homeworkService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("education:homework:query")
    @GetMapping("/{id}")
    public R<EduHomeworkVo> getInfo(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return R.ok(homeworkService.queryById(id));
    }

    @SaCheckPermission("education:homework:add")
    @Log(title = "编程作业", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduHomeworkBo bo) {
        return toAjax(homeworkService.insertByBo(bo));
    }

    @SaCheckPermission("education:homework:edit")
    @Log(title = "编程作业", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduHomeworkBo bo) {
        return toAjax(homeworkService.updateByBo(bo));
    }

    @SaCheckPermission("education:homework:remove")
    @Log(title = "编程作业", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return toAjax(homeworkService.deleteWithValidByIds(List.of(ids)));
    }

    @SaCheckPermission("education:homework:publish")
    @Log(title = "编程作业", businessType = BusinessType.UPDATE)
    @PutMapping("/publish/{id}")
    public R<Void> publish(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return toAjax(homeworkService.publish(id));
    }

    @SaCheckPermission("education:homework:review")
    @GetMapping("/{id}/submissions")
    public TableDataInfo<EduCodeSubmissionVo> submissions(@NotNull(message = "ID不能为空") @PathVariable Long id,
                                                          PageQuery pageQuery) {
        return homeworkService.submissions(id, pageQuery);
    }

    @SaCheckPermission("education:homework:review")
    @Log(title = "作业批阅", businessType = BusinessType.UPDATE)
    @PostMapping("/review")
    public R<Void> review(@Validated @RequestBody EduReviewBo bo) {
        return toAjax(homeworkService.review(bo));
    }

    // ---------------- 学生端 ----------------

    /**
     * 我的作业列表（含提交状态）
     */
    @SaCheckPermission("education:homework:my")
    @GetMapping("/my/list")
    public R<List<Map<String, Object>>> myList(@RequestParam(required = false) Long courseId) {
        return R.ok(homeworkService.myList(courseId));
    }

    /**
     * 提交作业（统一判分管线）
     */
    @SaCheckPermission("education:homework:my")
    @PostMapping("/submit")
    public R<EduCodeSubmissionVo> submit(@Validated @RequestBody EduCodeSubmitBo bo) {
        return R.ok(homeworkService.submit(bo));
    }

    /**
     * 某作业我的提交记录
     */
    @SaCheckPermission("education:homework:my")
    @GetMapping("/my/submissions/{homeworkId}")
    public R<List<EduCodeSubmissionVo>> mySubmissions(
        @NotNull(message = "作业不能为空") @PathVariable Long homeworkId) {
        return R.ok(homeworkService.mySubmissions(homeworkId));
    }

    private R<Void> toAjax(boolean ok) {
        return ok ? R.ok() : R.fail();
    }
}
