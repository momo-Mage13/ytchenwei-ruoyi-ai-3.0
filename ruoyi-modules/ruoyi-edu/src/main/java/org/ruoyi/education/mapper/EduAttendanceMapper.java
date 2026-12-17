package org.ruoyi.education.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduAttendance;
import org.ruoyi.education.domain.vo.EduAttendanceVo;

/**
 * 课堂出勤 Mapper 接口
 */
@Mapper
public interface EduAttendanceMapper extends BaseMapperPlus<EduAttendance, EduAttendanceVo> {
}
