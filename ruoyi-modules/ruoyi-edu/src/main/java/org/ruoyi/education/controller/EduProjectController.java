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
import org.ruoyi.education.domain.bo.EduDeliverableBo;
import org.ruoyi.education.domain.bo.EduPeerReviewBo;
import org.ruoyi.education.domain.bo.EduProjectBo;
import org.ruoyi.education.domain.vo.EduDeliverableVo;
import org.ruoyi.education.domain.vo.EduPeerReviewVo;
import org.ruoyi.education.domain.vo.EduProjectMemberVo;
import org.ruoyi.education.domain.vo.EduProjectVo;
import org.ruoyi.education.service.IEduProjectService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 课程项目：团队（C1）/ 成果库（C2）/ 同伴评审（C4）/ 督导总览数据
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/project")
public class EduProjectController {

    private final IEduProjectService projectService;

    // ================= 项目 =================

    @SaCheckPermission("education:project:list")
    @GetMapping("/list")
    public TableDataInfo<EduProjectVo> list(@RequestParam(required = false) Long courseId,
                                             @RequestParam(required = false) Integer status,
                                             PageQuery pageQuery) {
        return projectService.page(courseId, status, pageQuery);
    }

    @SaCheckPermission("education:project:list")
    @GetMapping("/{projectId}")
    public R<Map<String, Object>> detail(@NotNull @PathVariable Long projectId) {
        return R.ok(projectService.detail(projectId));
    }

    @SaCheckPermission("education:project:edit")
    @Log(title = "课程项目", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated @RequestBody EduProjectBo bo) {
        return projectService.add(bo) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:project:edit")
    @Log(title = "课程项目", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> update(@Validated @RequestBody EduProjectBo bo) {
        return projectService.update(bo) ? R.ok() : R.fail();
    }

    // ================= 团队 =================

    @SaCheckPermission("education:project:join")
    @Log(title = "项目团队", businessType = BusinessType.INSERT)
    @PutMapping("/join/{projectId}")
    public R<Void> join(@NotNull @PathVariable Long projectId) {
        return projectService.join(projectId) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:project:join")
    @Log(title = "项目团队", businessType = BusinessType.DELETE)
    @PutMapping("/leave/{projectId}")
    public R<Void> leave(@NotNull @PathVariable Long projectId) {
        return projectService.leave(projectId) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:project:join")
    @Log(title = "项目团队", businessType = BusinessType.UPDATE)
    @PutMapping("/contribution/{projectId}")
    public R<Void> contribution(@NotNull @PathVariable Long projectId,
                                @RequestBody Map<String, String> body) {
        return projectService.updateContribution(projectId, body.get("contributionDesc")) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:project:list")
    @GetMapping("/{projectId}/members")
    public R<List<EduProjectMemberVo>> members(@NotNull @PathVariable Long projectId) {
        return R.ok(projectService.members(projectId));
    }

    // ================= 成果 =================

    @SaCheckPermission("education:deliverable:add")
    @Log(title = "项目成果", businessType = BusinessType.INSERT)
    @PostMapping("/deliverable")
    public R<Void> addDeliverable(@Validated @RequestBody EduDeliverableBo bo) {
        return projectService.addDeliverable(bo) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:deliverable:list")
    @GetMapping("/deliverables")
    public TableDataInfo<EduDeliverableVo> deliverables(@RequestParam(required = false) Long projectId,
                                                         @RequestParam(required = false) Boolean publicOnly,
                                                         PageQuery pageQuery) {
        return projectService.deliverables(projectId, publicOnly, pageQuery);
    }

    // ================= 同伴评审 =================

    @SaCheckPermission("education:review:peer")
    @Log(title = "同伴评审", businessType = BusinessType.INSERT)
    @PostMapping("/review")
    public R<Void> submitReview(@Validated @RequestBody EduPeerReviewBo bo) {
        return projectService.submitReview(bo) ? R.ok() : R.fail();
    }

    @SaCheckPermission("education:review:peer")
    @GetMapping("/reviews")
    public TableDataInfo<EduPeerReviewVo> reviews(@RequestParam(required = false) Boolean given, PageQuery pageQuery) {
        return projectService.myReviews(given, pageQuery);
    }

    @SaCheckPermission("education:supervisor:view")
    @GetMapping("/overview")
    public R<List<Map<String, Object>>> overview() {
        return R.ok(projectService.overview());
    }

    @SaCheckPermission("education:project:edit")
    @Log(title = "课程项目", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty @PathVariable Long[] ids) {
        return projectService.deleteByIds(List.of(ids)) ? R.ok() : R.fail();
    }
}
