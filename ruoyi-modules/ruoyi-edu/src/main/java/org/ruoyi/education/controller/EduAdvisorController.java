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
import org.ruoyi.education.domain.vo.EduRiskFlagVo;
import org.ruoyi.education.service.IEduAdvisorService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 导师学业关注（E1）与院系督导总览（E2）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/advisor")
public class EduAdvisorController {

    private final IEduAdvisorService advisorService;

    @SaCheckPermission("education:advisor:view")
    @GetMapping("/students")
    public R<List<Map<String, Object>>> myStudents() {
        return R.ok(advisorService.myStudents());
    }

    @SaCheckPermission("education:advisor:view")
    @Log(title = "指导关系", businessType = BusinessType.INSERT)
    @PostMapping("/assign")
    public R<Void> assign(@NotEmpty @RequestBody List<Long> studentIds,
                          @RequestParam(required = false) String relationType) {
        return advisorService.assign(studentIds, relationType) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:advisor:view")
    @Log(title = "指导关系", businessType = BusinessType.UPDATE)
    @PutMapping("/unassign/{studentId}")
    public R<Void> unassign(@NotNull @PathVariable Long studentId) {
        return advisorService.unassign(studentId) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:advisor:view")
    @GetMapping("/students/{studentId}")
    public R<Map<String, Object>> studentDetail(@NotNull @PathVariable Long studentId) {
        return R.ok(advisorService.studentDetail(studentId));
    }

    @SaCheckPermission("education:supervisor:view")
    @GetMapping("/overview")
    public R<List<Map<String, Object>>> overview() {
        return R.ok(advisorService.overview());
    }

    @SaCheckPermission("education:supervisor:view")
    @Log(title = "学业预警", businessType = BusinessType.INSERT)
    @PostMapping("/risks/detect")
    public R<Integer> detect() {
        return R.ok(advisorService.detectRisks());
    }

    @SaCheckPermission("education:advisor:view")
    @GetMapping("/risks")
    public TableDataInfo<EduRiskFlagVo> risks(@RequestParam(required = false) Integer status, PageQuery pageQuery) {
        return advisorService.risks(status, pageQuery);
    }

    @SaCheckPermission("education:risk:handle")
    @Log(title = "学业预警", businessType = BusinessType.UPDATE)
    @PutMapping("/risks/{id}/{status}")
    public R<Void> handle(@NotNull @PathVariable Long id, @NotNull @PathVariable Integer status) {
        return advisorService.handleRisk(id, status) ? R.ok() : R.fail();
    }
}
