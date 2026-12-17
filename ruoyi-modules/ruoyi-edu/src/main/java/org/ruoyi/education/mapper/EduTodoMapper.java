package org.ruoyi.education.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduTodo;
import org.ruoyi.education.domain.vo.EduTodoVo;

/**
 * 学业待办 Mapper 接口
 */
@Mapper
public interface EduTodoMapper extends BaseMapperPlus<EduTodo, EduTodoVo> {
}
