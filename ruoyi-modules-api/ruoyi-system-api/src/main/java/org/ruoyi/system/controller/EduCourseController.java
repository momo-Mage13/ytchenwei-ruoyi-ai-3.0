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
import org.ruoyi.system.domain.bo.EduCourseBo;
import org.ruoyi.system.domain.vo.EduCourseVo;
import org.ruoyi.system.service.IEduCourseService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 课程管理Controller
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/edu/course")
public class EduCourseController {

    private final IEduCourseService eduCourseService;

    /**
     * 查询课程列表
     */
    @SaCheckPermission("edu:course:list")
    @GetMapping("/list")
    public TableDataInfo<EduCourseVo> list(EduCourseBo bo, PageQuery pageQuery) {
        return eduCourseService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出课程列表
     */
    @SaCheckPermission("edu:course:export")
    @Log(title = "课程管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(EduCourseBo bo, HttpServletResponse response) {
        List<EduCourseVo> list = eduCourseService.queryList(bo);
        ExcelUtil.exportExcel(list, "课程数据", EduCourseVo.class, response);
    }

    /**
     * 获取课程详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("edu:course:query")
    @GetMapping("/{id}")
    public R<EduCourseVo> getInfo(@NotNull(message = "主键不能为空")
                                  @PathVariable Long id) {
        return R.ok(eduCourseService.queryById(id));
    }

    /**
     * 新增课程
     */
    @SaCheckPermission("edu:course:add")
    @Log(title = "课程管理", businessType = BusinessType.INSERT)
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody EduCourseBo bo) {
        Boolean result = eduCourseService.insertByBo(bo);
        return result ? R.ok() : R.fail();
    }

    /**
     * 修改课程
     */
    @SaCheckPermission("edu:course:edit")
    @Log(title = "课程管理", businessType = BusinessType.UPDATE)
    @PutMapping()
    @PostMapping("/edit")
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EduCourseBo bo) {
        Boolean result = eduCourseService.updateByBo(bo);
        return result ? R.ok() : R.fail();
    }

    /**
     * 删除课程
     */
    @SaCheckPermission("edu:course:remove")
    @Log(title = "课程管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        Boolean result = eduCourseService.deleteWithValidByIds(Arrays.asList(ids), true);
        return result ? R.ok() : R.fail();
    }

    /**
     * 生成AI大纲
     */
    @SaCheckPermission("edu:course:generateOutline")
    @Log(title = "课程管理", businessType = BusinessType.OTHER)
    @PostMapping("/generateOutline")
    public R<String> generateOutline(@RequestBody EduCourseBo bo) {
        String outline = eduCourseService.generateAiOutline(bo.getCourseName(), bo.getCourseIntro());
        return R.ok("操作成功", outline);
    }
}
