package org.ruoyi.education.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduTopic;
import org.ruoyi.education.domain.vo.EduTopicVo;

/**
 * 课程研讨议题 Mapper 接口
 */
@Mapper
public interface EduTopicMapper extends BaseMapperPlus<EduTopic, EduTopicVo> {
}
