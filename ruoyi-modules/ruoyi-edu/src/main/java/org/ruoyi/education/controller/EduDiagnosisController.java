package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduDiagnosisSubmitBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.service.IAiDiagnosisService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * AI代码诊断（学生端）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/diagnosis")
public class EduDiagnosisController {

    private final IAiDiagnosisService diagnosisService;

    /**
     * 提交代码进行AI诊断
     */
    @SaCheckPermission("education:diagnosis:my")
    @PostMapping("/submit")
    public R<EduCodeSubmissionVo> submit(@Validated @RequestBody EduDiagnosisSubmitBo bo) {
        return R.ok(diagnosisService.submit(bo));
    }

    /**
     * 我的诊断记录（分页）
     */
    @SaCheckPermission("education:diagnosis:my")
    @GetMapping("/my/list")
    public TableDataInfo<EduCodeSubmissionVo> myList(PageQuery pageQuery) {
        return diagnosisService.myRecords(pageQuery);
    }

    /**
     * 我的诊断详情
     */
    @SaCheckPermission("education:diagnosis:my")
    @GetMapping("/my/{id}")
    public R<EduCodeSubmissionVo> myDetail(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return R.ok(diagnosisService.myDetail(id));
    }
}
