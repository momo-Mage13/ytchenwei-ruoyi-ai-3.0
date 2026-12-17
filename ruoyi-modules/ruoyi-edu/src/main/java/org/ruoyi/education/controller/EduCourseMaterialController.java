package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.education.domain.bo.EduCourseMaterialBo;
import org.ruoyi.education.domain.vo.EduCourseMaterialVo;
import org.ruoyi.education.service.IEduCourseMaterialService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 课程配套资料（课件/教案/教材，教师维护，学生下载）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/courseMaterial")
public class EduCourseMaterialController {

    private final IEduCourseMaterialService materialService;

    @SaCheckPermission("education:courseMaterial:list")
    @GetMapping("/list/{courseId}")
    public R<List<EduCourseMaterialVo>> list(@NotNull(message = "课程ID不能为空") @PathVariable Long courseId) {
        return R.ok(materialService.listByCourse(courseId));
    }

    @SaCheckPermission("education:courseMaterial:add")
    @Log(title = "课程资料", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public R<Void> add(@Validated(AddGroup.class) EduCourseMaterialBo bo,
                       @RequestParam(value = "file", required = false) MultipartFile file,
                       @RequestParam(value = "syncKb", required = false, defaultValue = "false") Boolean syncKb) {
        return toAjax(materialService.add(bo, file, syncKb));
    }

    @SaCheckPermission("education:courseMaterial:remove")
    @Log(title = "课程资料", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return toAjax(materialService.removeByIds(List.of(ids)));
    }

    private R<Void> toAjax(boolean ok) {
        return ok ? R.ok() : R.fail("操作失败");
    }
}
