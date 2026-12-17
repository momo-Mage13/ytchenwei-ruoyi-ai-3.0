package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduQuestionBo;
import org.ruoyi.education.domain.vo.EduQuestionVo;

import java.util.List;

/**
 * 练习题库服务（教师CRUD；学生练习列表见 IEduExerciseService）
 */
public interface IEduQuestionService {

    TableDataInfo<EduQuestionVo> queryPageList(EduQuestionBo bo, PageQuery pageQuery);

    EduQuestionVo queryById(Long id);

    Boolean insertByBo(EduQuestionBo bo);

    Boolean updateByBo(EduQuestionBo bo);

    Boolean deleteWithValidByIds(List<Long> ids);
}
