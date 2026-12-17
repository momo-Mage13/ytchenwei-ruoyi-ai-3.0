package org.ruoyi.education.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduQuiz;
import org.ruoyi.education.domain.vo.EduQuizVo;

/**
 * 随堂测验 Mapper 接口
 */
@Mapper
public interface EduQuizMapper extends BaseMapperPlus<EduQuiz, EduQuizVo> {
}
