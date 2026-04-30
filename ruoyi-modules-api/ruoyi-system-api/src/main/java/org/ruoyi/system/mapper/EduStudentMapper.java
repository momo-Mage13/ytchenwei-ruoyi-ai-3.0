package org.ruoyi.system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.system.domain.EduStudent;
import org.ruoyi.system.domain.vo.EduStudentVo;

/**
 * 学生Mapper接口
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
@Mapper
public interface EduStudentMapper extends BaseMapperPlus<EduStudent, EduStudentVo> {

}
