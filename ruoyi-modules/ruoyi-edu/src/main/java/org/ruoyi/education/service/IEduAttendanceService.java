package org.ruoyi.education.service;

import org.ruoyi.education.domain.vo.EduAttendanceVo;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 课堂出勤 Service 接口
 */
public interface IEduAttendanceService {

    /** 教师发起考勤：为选课学生生成当日记录 */
    Boolean launch(Long courseId, LocalDate date);

    /** 某日考勤名单（教师） */
    List<EduAttendanceVo> listByDate(Long courseId, LocalDate date);

    /** 修改单个学生考勤状态 */
    Boolean updateStatus(Long id, Integer status, String remark);

    /** 学生签到（本人当日） */
    Boolean checkin(Long courseId);

    /** 我的出勤记录 */
    List<EduAttendanceVo> myRecords(Long courseId);

    /** 课程出勤统计：出勤率、各状态人数 */
    Map<String, Object> stats(Long courseId);
}
