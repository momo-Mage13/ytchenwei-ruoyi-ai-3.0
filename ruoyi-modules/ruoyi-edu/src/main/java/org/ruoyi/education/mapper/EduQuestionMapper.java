package org.ruoyi.education.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduQuestion;
import org.ruoyi.education.domain.vo.EduQuestionVo;

@Mapper
public interface EduQuestionMapper extends BaseMapperPlus<EduQuestion, EduQuestionVo> {
}
