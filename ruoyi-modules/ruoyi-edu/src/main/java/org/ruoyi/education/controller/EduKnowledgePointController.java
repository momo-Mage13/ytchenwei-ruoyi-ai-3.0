package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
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
import org.ruoyi.education.domain.bo.EduKnowledgePointBo;
import org.ruoyi.education.domain.vo.EduKnowledgePointVo;
import org.ruoyi.education.service.IEduKnowledgePointService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程知识点管理
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/knowledgePoint")
public class EduKnowledgePointController {

    private final IEduKnowledgePointService knowledgePointService;

    /**
     * 查询知识点列表（分页）
     */
    @SaCheckPermission("education:knowledgePoint:list")
    @GetMapping("/list")
    public TableDataInfo<EduKnowledgePointVo> list(EduKnowledgePointBo bo, PageQuery pageQuery) {
        return knowledgePointService.queryPageList(bo, pageQuery);
    }

    /**
     * 全量知识点（不分页，下拉选择用；学生练习页过滤也使用）
     */
    @SaCheckPermission(value = {"education:knowledgePoint:list", "education:exercise:practice"}, mode = SaMode.OR)
    @GetMapping("/all")
    public R<List<EduKnowledgePointVo>> all(EduKnowledgePointBo bo) {
        return R.ok(knowledgePointService.queryList(bo));
    }

    @SaCheckPermission("education:knowledgePoint:query")
    @GetMapping("/{id}")
    public R<EduKnowledgePointVo> getInfo(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return R.ok(knowledgePointService.queryById(id));
    }

    @SaCheckPermission("education:knowledgePoint:add")
    @Log(title = "知识点", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduKnowledgePointBo bo) {
        return toAjax(knowledgePointService.insertByBo(bo));
    }

    @SaCheckPermission("education:knowledgePoint:edit")
    @Log(title = "知识点", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduKnowledgePointBo bo) {
        return toAjax(knowledgePointService.updateByBo(bo));
    }

    @SaCheckPermission("education:knowledgePoint:remove")
    @Log(title = "知识点", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return toAjax(knowledgePointService.deleteWithValidByIds(List.of(ids)));
    }

    private R<Void> toAjax(boolean ok) {
        return ok ? R.ok() : R.fail();
    }
}
