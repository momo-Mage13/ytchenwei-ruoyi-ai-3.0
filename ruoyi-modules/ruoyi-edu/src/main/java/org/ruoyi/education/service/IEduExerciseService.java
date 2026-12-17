package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduAnswerBo;
import org.ruoyi.education.domain.bo.EduCodeSubmitBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.domain.vo.EduQuestionVo;

import java.util.List;
import java.util.Map;

/**
 * 学生题库练习服务：单选即答即判、编程题走统一判分管线，结果进学习档案
 */
public interface IEduExerciseService {

    /** 练习题列表（隐藏答案与解析） */
    List<EduQuestionVo> practiceList(Long courseId, Long knowledgePointId, Integer type);

    /** 单选题作答：判对错并记录 */
    Map<String, Object> answer(EduAnswerBo bo);

    /** 编程题提交：统一判分管线 */
    EduCodeSubmissionVo submit(EduCodeSubmitBo bo);

    /** 我的编程题提交记录 */
    TableDataInfo<EduCodeSubmissionVo> myRecords(PageQuery pageQuery);

    /** 我的练习统计 */
    Map<String, Object> myStats();
}
