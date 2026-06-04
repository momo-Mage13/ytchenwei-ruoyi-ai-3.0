package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.common.web.core.BaseController;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduLearningPathBo;
import org.ruoyi.education.domain.vo.EduLearningPathVo;
import org.ruoyi.education.service.IEduLearningPathService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学习路径Controller
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/learningPath")
public class EduLearningPathController extends BaseController {

    private final IEduLearningPathService learningPathService;

    /**
     * 查询学习路径列表
     */
    @SaCheckPermission("education:learningPath:list")
    @GetMapping("/list")
    public TableDataInfo<EduLearningPathVo> list(EduLearningPathBo bo, PageQuery pageQuery) {
        return learningPathService.queryPageList(bo, pageQuery);
    }

    /**
     * 获取学习路径详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("education:learningPath:query")
    @GetMapping("/{id}")
    public R<EduLearningPathVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(learningPathService.queryById(id));
    }

    /**
     * 新增学习路径
     */
    @SaCheckPermission("education:learningPath:add")
    @Log(title = "学习路径", businessType = BusinessType.INSERT)
    @PostMapping()
    public R<Void> add(@Validated @RequestBody EduLearningPathBo bo) {
        return toAjax(learningPathService.insertByBo(bo));
    }

    /**
     * 修改学习路径
     */
    @SaCheckPermission("education:learningPath:edit")
    @Log(title = "学习路径", businessType = BusinessType.UPDATE)
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody EduLearningPathBo bo) {
        return toAjax(learningPathService.updateByBo(bo));
    }

    /**
     * 删除学习路径
     *
     * @param ids 主键串
     */
    @SaCheckPermission("education:learningPath:remove")
    @Log(title = "学习路径", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(learningPathService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * AI生成学习路径
     *
     * @param params 参数(studentId, courseId)
     */
    @SaCheckPermission("education:learningPath:generate")
    @Log(title = "AI生成学习路径", businessType = BusinessType.OTHER)
    @PostMapping("/generate")
    public R<String> generateAiPath(@RequestBody Map<String, Long> params) {
        Long studentId = params.get("studentId");
        Long courseId = params.get("courseId");
        
        if (studentId == null || courseId == null) {
            return R.fail("学生ID和课程ID不能为空");
        }
        
        String pathData = learningPathService.generateAiLearningPath(studentId, courseId);
        return R.ok(pathData);
    }

    /**
     * 根据学生ID查询学习路径列表
     *
     * @param studentId 学生ID
     */
    @SaCheckPermission("education:learningPath:query")
    @GetMapping("/student/{studentId}")
    public R<List<EduLearningPathVo>> getByStudentId(@NotNull(message = "学生ID不能为空") @PathVariable Long studentId) {
        EduLearningPathBo bo = new EduLearningPathBo();
        bo.setStudentId(studentId);
        List<EduLearningPathVo> list = learningPathService.queryList(bo);
        return R.ok(list);
    }

    /**
     * 更新学习进度
     *
     * @param id          学习路径ID
     * @param currentStep 当前步骤
     */
    @SaCheckPermission("education:learningPath:edit")
    @Log(title = "更新学习进度", businessType = BusinessType.UPDATE)
    @PutMapping("/progress/{id}")
    public R<Void> updateProgress(@NotNull(message = "学习路径ID不能为空") @PathVariable Long id,
                                   @RequestBody Map<String, Object> params) {
        EduLearningPathVo vo = learningPathService.queryById(id);
        if (vo == null) {
            return R.fail("学习路径不存在");
        }

        EduLearningPathBo bo = new EduLearningPathBo();
        bo.setId(id);
        
        Integer currentStep = (Integer) params.get("currentStep");
        if (currentStep != null) {
            bo.setCurrentStep(currentStep);
        }
        
        // 计算进度
        if (vo.getTotalSteps() != null && vo.getTotalSteps() > 0) {
            int step = currentStep != null ? currentStep : vo.getCurrentStep();
            double progress = (double) step / vo.getTotalSteps() * 100;
            bo.setProgress(java.math.BigDecimal.valueOf(progress));
        }
        
        // 如果完成所有步骤，更新状态
        if (currentStep != null && vo.getTotalSteps() != null && currentStep >= vo.getTotalSteps()) {
            bo.setStatus("1"); // 已完成
        }
        
        return toAjax(learningPathService.updateByBo(bo));
    }
}
