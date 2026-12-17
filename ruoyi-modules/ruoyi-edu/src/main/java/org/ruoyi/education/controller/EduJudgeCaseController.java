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
import org.ruoyi.education.domain.bo.EduJudgeCaseBo;
import org.ruoyi.education.domain.vo.EduJudgeCaseVo;
import org.ruoyi.education.service.IEduJudgeCaseService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 统一测试用例管理（教师端；学生端任何接口不得返回期望输出）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/judgeCase")
public class EduJudgeCaseController {

    private final IEduJudgeCaseService judgeCaseService;

    /**
     * 按业务查询用例列表（bizType 2作业 3练习 4实训关卡）
     */
    @SaCheckPermission(value = {"education:homework:list", "education:question:list", "education:training:list"}, mode = SaMode.OR)
    @GetMapping("/list")
    public R<List<EduJudgeCaseVo>> list(EduJudgeCaseBo bo) {
        return R.ok(judgeCaseService.queryList(bo));
    }

    @SaCheckPermission(value = {"education:homework:query", "education:question:query", "education:training:query"}, mode = SaMode.OR)
    @GetMapping("/{id}")
    public R<EduJudgeCaseVo> getInfo(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return R.ok(judgeCaseService.queryById(id));
    }

    @SaCheckPermission(value = {"education:homework:add", "education:question:add", "education:training:add"}, mode = SaMode.OR)
    @Log(title = "测试用例", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduJudgeCaseBo bo) {
        return toAjax(judgeCaseService.insertByBo(bo));
    }

    @SaCheckPermission(value = {"education:homework:edit", "education:question:edit", "education:training:edit"}, mode = SaMode.OR)
    @Log(title = "测试用例", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduJudgeCaseBo bo) {
        return toAjax(judgeCaseService.updateByBo(bo));
    }

    @SaCheckPermission(value = {"education:homework:remove", "education:question:remove", "education:training:remove"}, mode = SaMode.OR)
    @Log(title = "测试用例", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return toAjax(judgeCaseService.deleteByIds(List.of(ids)));
    }

    private R<Void> toAjax(boolean ok) {
        return ok ? R.ok() : R.fail();
    }
}
