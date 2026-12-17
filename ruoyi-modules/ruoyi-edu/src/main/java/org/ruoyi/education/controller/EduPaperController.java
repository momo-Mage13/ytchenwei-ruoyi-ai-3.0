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
import org.ruoyi.education.domain.bo.EduPaperBo;
import org.ruoyi.education.domain.vo.EduPaperVo;
import org.ruoyi.education.service.IEduPaperService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 组卷与任务编排
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/paper")
public class EduPaperController {

    private final IEduPaperService paperService;

    /**
     * 试卷/任务列表（教师端）
     */
    @SaCheckPermission("education:paper:list")
    @GetMapping("/list")
    public TableDataInfo<EduPaperVo> list(EduPaperBo bo, PageQuery pageQuery) {
        return paperService.queryPageList(bo, pageQuery);
    }

    /**
     * 我的任务（学生端）
     */
    @SaCheckPermission("education:paper:list")
    @GetMapping("/my")
    public TableDataInfo<EduPaperVo> my(@RequestParam(required = false) Long courseId, PageQuery pageQuery) {
        return paperService.myPage(courseId, pageQuery);
    }

    /**
     * 详情（含题目）
     */
    @SaCheckPermission("education:paper:list")
    @GetMapping("/{paperId}")
    public R<Map<String, Object>> detail(@NotNull(message = "ID不能为空") @PathVariable Long paperId) {
        return R.ok(paperService.detail(paperId));
    }

    /**
     * 新增
     */
    @SaCheckPermission("education:paper:add")
    @Log(title = "组卷与任务", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduPaperBo bo) {
        return paperService.insertByBo(bo) ? R.ok() : R.fail();
    }

    /**
     * 修改
     */
    @SaCheckPermission("education:paper:edit")
    @Log(title = "组卷与任务", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduPaperBo bo) {
        return paperService.updateByBo(bo) ? R.ok() : R.fail();
    }

    /**
     * 删除
     */
    @SaCheckPermission("education:paper:remove")
    @Log(title = "组卷与任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return paperService.deleteByIds(List.of(ids)) ? R.ok() : R.fail();
    }

    /**
     * 发布
     */
    @SaCheckPermission("education:paper:publish")
    @Log(title = "组卷与任务", businessType = BusinessType.UPDATE)
    @PutMapping("/publish/{paperId}")
    public R<Void> publish(@NotNull(message = "ID不能为空") @PathVariable Long paperId) {
        return paperService.publish(paperId) ? R.ok() : R.fail();
    }
}
