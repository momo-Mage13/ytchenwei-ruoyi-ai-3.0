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
import org.ruoyi.education.domain.bo.EduReviewBo;
import org.ruoyi.education.domain.bo.EduTrainingBo;
import org.ruoyi.education.domain.bo.EduTrainingRunBo;
import org.ruoyi.education.domain.bo.EduTrainingStageBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.domain.vo.EduTrainingStageVo;
import org.ruoyi.education.domain.vo.EduTrainingVo;
import org.ruoyi.education.service.IEduTrainingService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 实训管理（教师端项目/关卡/复核 + 学生端工作台/运行/提交）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/training")
public class EduTrainingController {

    private final IEduTrainingService trainingService;

    // ================= 教师端 =================

    @SaCheckPermission("education:training:list")
    @GetMapping("/list")
    public TableDataInfo<EduTrainingVo> list(EduTrainingBo bo, PageQuery pageQuery) {
        return trainingService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("education:training:query")
    @GetMapping("/{id}")
    public R<EduTrainingVo> getInfo(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return R.ok(trainingService.queryById(id));
    }

    @SaCheckPermission("education:training:add")
    @Log(title = "实训项目", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduTrainingBo bo) {
        return toAjax(trainingService.insertByBo(bo));
    }

    @SaCheckPermission("education:training:edit")
    @Log(title = "实训项目", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduTrainingBo bo) {
        return toAjax(trainingService.updateByBo(bo));
    }

    @SaCheckPermission("education:training:remove")
    @Log(title = "实训项目", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return toAjax(trainingService.deleteWithValidByIds(List.of(ids)));
    }

    @SaCheckPermission("education:training:publish")
    @Log(title = "实训项目", businessType = BusinessType.UPDATE)
    @PutMapping("/publish/{id}")
    public R<Void> publish(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return toAjax(trainingService.publish(id));
    }

    /**
     * 实训关卡列表（教师维护用，含完整字段）
     */
    @SaCheckPermission("education:training:query")
    @GetMapping("/{id}/stages")
    public R<List<EduTrainingStageVo>> stages(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return R.ok(trainingService.stageList(id));
    }

    @SaCheckPermission("education:training:edit")
    @Log(title = "实训关卡", businessType = BusinessType.INSERT)
    @PostMapping("/stage")
    public R<Void> stageAdd(@Validated(AddGroup.class) @RequestBody EduTrainingStageBo bo) {
        return toAjax(trainingService.stageInsert(bo));
    }

    @SaCheckPermission("education:training:edit")
    @Log(title = "实训关卡", businessType = BusinessType.UPDATE)
    @PutMapping("/stage")
    public R<Void> stageEdit(@Validated(EditGroup.class) @RequestBody EduTrainingStageBo bo) {
        return toAjax(trainingService.stageUpdate(bo));
    }

    @SaCheckPermission("education:training:edit")
    @Log(title = "实训关卡", businessType = BusinessType.DELETE)
    @DeleteMapping("/stage/{ids}")
    public R<Void> stageRemove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return toAjax(trainingService.stageDelete(List.of(ids)));
    }

    /**
     * 实训提交列表（stageId为空查整个实训）
     */
    @SaCheckPermission("education:training:review")
    @GetMapping("/{id}/submissions")
    public TableDataInfo<EduCodeSubmissionVo> submissions(@NotNull(message = "ID不能为空") @PathVariable Long id,
                                                          @RequestParam(required = false) Long stageId,
                                                          PageQuery pageQuery) {
        return trainingService.submissions(id, stageId, pageQuery);
    }

    @SaCheckPermission("education:training:review")
    @Log(title = "实训复核", businessType = BusinessType.UPDATE)
    @PostMapping("/review")
    public R<Void> review(@Validated @RequestBody EduReviewBo bo) {
        return toAjax(trainingService.review(bo));
    }

    // ================= 学生端 =================

    /**
     * 我的实训列表（含进度与下一关）
     */
    @SaCheckPermission("education:training:my")
    @GetMapping("/my/list")
    public R<List<Map<String, Object>>> myList(@RequestParam(required = false) Long courseId) {
        return R.ok(trainingService.myList(courseId));
    }

    /**
     * 实训工作台（任务书+指导书+关卡+我的状态；不含用例期望输出）
     */
    @SaCheckPermission("education:training:my")
    @GetMapping("/my/{id}/workbench")
    public R<Map<String, Object>> workbench(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return R.ok(trainingService.workbench(id));
    }

    /**
     * 自定义输入运行（不计分）
     */
    @SaCheckPermission("education:training:my")
    @PostMapping("/my/run")
    public R<Map<String, Object>> run(@Validated @RequestBody EduTrainingRunBo bo) {
        return R.ok(trainingService.run(bo.getStageId(), bo.getCode(), bo.getStdin()));
    }

    /**
     * 提交关卡代码（判分+通关判定）
     */
    @SaCheckPermission("education:training:my")
    @PostMapping("/my/submit")
    public R<EduCodeSubmissionVo> submit(@Validated @RequestBody EduCodeSubmitBo bo) {
        return R.ok(trainingService.submit(bo));
    }

    /**
     * 关卡我的提交历史
     */
    @SaCheckPermission("education:training:my")
    @GetMapping("/my/submissions/{stageId}")
    public R<List<EduCodeSubmissionVo>> mySubmissions(
        @NotNull(message = "关卡不能为空") @PathVariable Long stageId) {
        return R.ok(trainingService.myStageSubmissions(stageId));
    }

    private R<Void> toAjax(boolean ok) {
        return ok ? R.ok() : R.fail();
    }
}
