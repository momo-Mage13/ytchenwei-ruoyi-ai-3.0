package org.ruoyi.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.common.excel.utils.ExcelUtil;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.system.domain.bo.EduStudentBo;
import org.ruoyi.system.domain.vo.EduStudentVo;
import org.ruoyi.system.service.IEduStudentService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 学生管理Controller
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/edu/student")
public class EduStudentController {

    private final IEduStudentService eduStudentService;

    /**
     * 查询学生列表
     */
    @SaCheckPermission("edu:student:list")
    @GetMapping("/list")
    public TableDataInfo<EduStudentVo> list(EduStudentBo bo, PageQuery pageQuery) {
        return eduStudentService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出学生列表
     */
    @SaCheckPermission("edu:student:export")
    @Log(title = "学生管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(EduStudentBo bo, HttpServletResponse response) {
        List<EduStudentVo> list = eduStudentService.queryList(bo);
        ExcelUtil.exportExcel(list, "学生数据", EduStudentVo.class, response);
    }

    /**
     * 获取学生详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("edu:student:query")
    @GetMapping("/{id}")
    public R<EduStudentVo> getInfo(@NotNull(message = "主键不能为空")
                                   @PathVariable Long id) {
        return R.ok(eduStudentService.queryById(id));
    }

    /**
     * 新增学生
     */
    @SaCheckPermission("edu:student:add")
    @Log(title = "学生管理", businessType = BusinessType.INSERT)
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduStudentBo bo) {
        Boolean result = eduStudentService.insertByBo(bo);
        return result ? R.ok() : R.fail();
    }

    /**
     * 修改学生
     */
    @SaCheckPermission("edu:student:edit")
    @Log(title = "学生管理", businessType = BusinessType.UPDATE)
    @PutMapping()
    @PostMapping("/edit")
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduStudentBo bo) {
        Boolean result = eduStudentService.updateByBo(bo);
        return result ? R.ok() : R.fail();
    }

    /**
     * 删除学生
     */
    @SaCheckPermission("edu:student:remove")
    @Log(title = "学生管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        Boolean result = eduStudentService.deleteWithValidByIds(Arrays.asList(ids), true);
        return result ? R.ok() : R.fail();
    }

    /**
     * 分析学生学习行为
     */
    @SaCheckPermission("edu:student:analyze")
    @Log(title = "学生管理", businessType = BusinessType.OTHER)
    @PostMapping("/analyze/{studentId}")
    public R<String> analyzeStudentBehavior(@NotNull(message = "学生ID不能为空")
                                            @PathVariable Long studentId) {
        String analysis = eduStudentService.analyzeStudentBehavior(studentId);
        return R.ok("操作成功", analysis);
    }
}
