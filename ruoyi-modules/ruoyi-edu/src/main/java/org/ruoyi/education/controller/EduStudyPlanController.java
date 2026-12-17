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
import org.ruoyi.education.domain.EduPlanReview;
import org.ruoyi.education.domain.bo.EduPlanReviewBo;
import org.ruoyi.education.domain.bo.EduStudyPlanBo;
import org.ruoyi.education.domain.vo.EduStudyPlanVo;
import org.ruoyi.education.service.IEduStudyPlanService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 自主学习计划与阶段复盘（A4）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/study-plan")
public class EduStudyPlanController {

    private final IEduStudyPlanService planService;

    @SaCheckPermission("education:plan:own")
    @GetMapping("/my")
    public TableDataInfo<EduStudyPlanVo> my(@RequestParam(required = false) Integer status, PageQuery pageQuery) {
        return planService.myPage(status, pageQuery);
    }

    @SaCheckPermission("education:plan:own")
    @Log(title = "学习计划", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated @RequestBody EduStudyPlanBo bo) {
        return planService.add(bo) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:plan:own")
    @Log(title = "学习计划", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> update(@Validated @RequestBody EduStudyPlanBo bo) {
        return planService.update(bo) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:plan:own")
    @Log(title = "学习计划", businessType = BusinessType.UPDATE)
    @PutMapping("/status/{id}/{status}")
    public R<Void> changeStatus(@NotNull @PathVariable Long id, @NotNull @PathVariable Integer status) {
        return planService.changeStatus(id, status) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:plan:own")
    @Log(title = "学习计划", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty @PathVariable Long[] ids) {
        return planService.deleteByIds(List.of(ids)) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:plan:own")
    @Log(title = "阶段复盘", businessType = BusinessType.INSERT)
    @PostMapping("/review")
    public R<Void> addReview(@Validated @RequestBody EduPlanReviewBo bo) {
        return planService.addReview(bo) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:plan:own")
    @GetMapping("/reviews/{planId}")
    public R<List<EduPlanReview>> reviews(@NotNull @PathVariable Long planId) {
        return R.ok(planService.reviews(planId));
    }

    @SaCheckPermission("education:plan:own")
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@NotNull @PathVariable Long id) {
        return R.ok(Map.of("reviews", planService.reviews(id)));
    }
}
