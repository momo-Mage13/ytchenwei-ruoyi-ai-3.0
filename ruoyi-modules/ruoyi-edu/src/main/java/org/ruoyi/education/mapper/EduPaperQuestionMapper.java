package org.ruoyi.education.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduPaperQuestion;

/**
 * 试卷题目关联 Mapper 接口
 */
@Mapper
public interface EduPaperQuestionMapper extends BaseMapperPlus<EduPaperQuestion, EduPaperQuestion> {
}
