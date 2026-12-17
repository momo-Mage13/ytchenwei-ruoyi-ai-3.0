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
import org.ruoyi.education.domain.bo.EduReviewItemBo;
import org.ruoyi.education.domain.vo.EduReviewItemVo;
import org.ruoyi.education.service.IEduReviewItemService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学习复盘记录（学生端）
 * <p>答错题目与未通过用例按知识点归档，支持查看解析、标记掌握、薄弱点统计</p>
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/reviewItem")
public class EduReviewItemController {

    private final IEduReviewItemService reviewItemService;

    /**
     * 我的复盘条目（分页，仅本人数据）
     */
    @SaCheckPermission("education:reviewItem:list")
    @GetMapping("/list")
    public TableDataInfo<EduReviewItemVo> list(EduReviewItemBo bo, PageQuery pageQuery) {
        return reviewItemService.queryPageList(bo, pageQuery);
    }

    /**
     * 我的复盘统计（总量、掌握率、按来源与知识点分布）
     */
    @SaCheckPermission("education:reviewItem:list")
    @GetMapping("/stats/mine")
    public R<Map<String, Object>> statsMine() {
        return R.ok(reviewItemService.myStats());
    }

    /**
     * 复盘条目详情
     */
    @SaCheckPermission("education:reviewItem:query")
    @GetMapping("/{id}")
    public R<EduReviewItemVo> getInfo(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return R.ok(reviewItemService.queryById(id));
    }

    /**
     * 手动归档一条复盘记录
     */
    @SaCheckPermission("education:reviewItem:add")
    @Log(title = "学习复盘", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduReviewItemBo bo) {
        return toAjax(reviewItemService.insertByBo(bo));
    }

    /**
     * 修正解析与参考答案
     */
    @SaCheckPermission("education:reviewItem:edit")
    @Log(title = "学习复盘", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduReviewItemBo bo) {
        return toAjax(reviewItemService.updateByBo(bo));
    }

    /**
     * 标记已掌握（移出待补强列表）
     */
    @SaCheckPermission("education:reviewItem:master")
    @Log(title = "学习复盘", businessType = BusinessType.UPDATE)
    @PutMapping("/master/{id}")
    public R<Void> master(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return toAjax(reviewItemService.master(id));
    }

    /**
     * 批量删除复盘记录
     */
    @SaCheckPermission("education:reviewItem:remove")
    @Log(title = "学习复盘", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return toAjax(reviewItemService.deleteByIds(List.of(ids)));
    }

    private R<Void> toAjax(boolean ok) {
        return ok ? R.ok() : R.fail();
    }
}
