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
import org.ruoyi.education.domain.bo.EduQuestionBo;
import org.ruoyi.education.domain.vo.EduQuestionVo;
import org.ruoyi.education.service.IEduQuestionService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 练习题库管理（教师端）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/question")
public class EduQuestionController {

    private final IEduQuestionService questionService;

    @SaCheckPermission("education:question:list")
    @GetMapping("/list")
    public TableDataInfo<EduQuestionVo> list(EduQuestionBo bo, PageQuery pageQuery) {
        return questionService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("education:question:query")
    @GetMapping("/{id}")
    public R<EduQuestionVo> getInfo(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return R.ok(questionService.queryById(id));
    }

    @SaCheckPermission("education:question:add")
    @Log(title = "题库", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduQuestionBo bo) {
        return toAjax(questionService.insertByBo(bo));
    }

    @SaCheckPermission("education:question:edit")
    @Log(title = "题库", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduQuestionBo bo) {
        return toAjax(questionService.updateByBo(bo));
    }

    @SaCheckPermission("education:question:remove")
    @Log(title = "题库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return toAjax(questionService.deleteWithValidByIds(List.of(ids)));
    }

    private R<Void> toAjax(boolean ok) {
        return ok ? R.ok() : R.fail();
    }
}
