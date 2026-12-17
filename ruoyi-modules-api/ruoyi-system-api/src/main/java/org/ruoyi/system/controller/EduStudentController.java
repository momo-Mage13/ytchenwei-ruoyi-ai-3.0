package org.ruoyi.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.StringUtils;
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
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
     * 导入学生（按学号存在即更新）
     */
    @SaCheckPermission("edu:student:import")
    @Log(title = "学生管理", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> importData(@RequestPart("file") MultipartFile file) throws Exception {
        List<EduStudentVo> rows = ExcelUtil.importExcel(file.getInputStream(), EduStudentVo.class);
        int insert = 0;
        int update = 0;
        for (EduStudentVo row : rows) {
            if (StringUtils.isBlank(row.getStudentNo()) || StringUtils.isBlank(row.getName())) {
                throw new ServiceException("存在学号或姓名为空的行，请检查模板");
            }
            EduStudentBo query = new EduStudentBo();
            query.setStudentNo(row.getStudentNo());
            List<EduStudentVo> exist = eduStudentService.queryList(query);
            EduStudentBo bo = new EduStudentBo();
            bo.setStudentNo(row.getStudentNo());
            bo.setName(row.getName());
            bo.setGender(row.getGender());
            bo.setAge(row.getAge());
            bo.setPhone(row.getPhone());
            bo.setEmail(row.getEmail());
            bo.setClazz(row.getClazz());
            bo.setMajor(row.getMajor());
            bo.setAddress(row.getAddress());
            bo.setUserId(row.getUserId());
            bo.setStatus(row.getStatus() == null ? "0" : row.getStatus());
            if (exist.isEmpty()) {
                bo.setId(null);
                eduStudentService.insertByBo(bo);
                insert++;
            } else {
                bo.setId(exist.get(0).getId());
                eduStudentService.updateByBo(bo);
                update++;
            }
        }
        return R.ok("导入完成：新增" + insert + "条，更新" + update + "条");
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(List.of(), "学生数据", EduStudentVo.class, response);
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
