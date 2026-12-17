package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduAnswerBo;
import org.ruoyi.education.domain.bo.EduCodeSubmitBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.domain.vo.EduQuestionVo;
import org.ruoyi.education.service.IEduExerciseService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生题库练习
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/exercise")
public class EduExerciseController {

    private final IEduExerciseService exerciseService;

    /**
     * 练习题列表（不含答案）
     */
    @SaCheckPermission("education:exercise:practice")
    @GetMapping("/practice/list")
    public R<List<EduQuestionVo>> practiceList(@RequestParam(required = false) Long courseId,
                                               @RequestParam(required = false) Long knowledgePointId,
                                               @RequestParam(required = false) Integer type) {
        return R.ok(exerciseService.practiceList(courseId, knowledgePointId, type));
    }

    /**
     * 单选题作答（即答即判，返回正确答案与解析）
     */
    @SaCheckPermission("education:exercise:practice")
    @PostMapping("/answer")
    public R<Map<String, Object>> answer(@Validated @RequestBody EduAnswerBo bo) {
        return R.ok(exerciseService.answer(bo));
    }

    /**
     * 编程题提交（统一判分管线）
     */
    @SaCheckPermission("education:exercise:practice")
    @PostMapping("/submit")
    public R<EduCodeSubmissionVo> submit(@Validated @RequestBody EduCodeSubmitBo bo) {
        return R.ok(exerciseService.submit(bo));
    }

    /**
     * 我的编程题提交记录
     */
    @SaCheckPermission("education:exercise:practice")
    @GetMapping("/my/records")
    public TableDataInfo<EduCodeSubmissionVo> myRecords(PageQuery pageQuery) {
        return exerciseService.myRecords(pageQuery);
    }

    /**
     * 我的练习统计
     */
    @SaCheckPermission("education:exercise:practice")
    @GetMapping("/my/stats")
    public R<Map<String, Object>> myStats() {
        return R.ok(exerciseService.myStats());
    }
}
