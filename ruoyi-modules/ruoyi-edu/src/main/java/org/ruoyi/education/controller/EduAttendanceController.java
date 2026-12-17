package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.education.domain.vo.EduAttendanceVo;
import org.ruoyi.education.service.IEduAttendanceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 课堂出勤（教师发起/登记 + 学生签到/查询）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/attendance")
public class EduAttendanceController {

    private final IEduAttendanceService attendanceService;

    /**
     * 教师发起考勤（为选课学生生成当日记录）
     */
    @SaCheckPermission("education:attendance:launch")
    @Log(title = "课堂考勤", businessType = BusinessType.INSERT)
    @PostMapping("/launch")
    public R<Void> launch(@RequestParam Long courseId,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        attendanceService.launch(courseId, date);
        return R.ok();
    }

    /**
     * 某日考勤名单
     */
    @SaCheckPermission("education:attendance:list")
    @GetMapping("/list")
    public R<List<EduAttendanceVo>> list(@RequestParam Long courseId,
                                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return R.ok(attendanceService.listByDate(courseId, date));
    }

    /**
     * 修改考勤状态
     */
    @SaCheckPermission("education:attendance:edit")
    @Log(title = "课堂考勤", businessType = BusinessType.UPDATE)
    @PutMapping("/status")
    public R<Void> updateStatus(@RequestParam Long id,
                               @RequestParam Integer status,
                               @RequestParam(required = false) String remark) {
        return attendanceService.updateStatus(id, status, remark) ? R.ok() : R.fail();
    }

    /**
     * 学生签到
     */
    @SaCheckPermission("education:attendance:my")
    @Log(title = "课堂签到", businessType = BusinessType.UPDATE)
    @PutMapping("/checkin")
    public R<Void> checkin(@RequestParam Long courseId) {
        return attendanceService.checkin(courseId) ? R.ok() : R.fail();
    }

    /**
     * 我的出勤记录
     */
    @SaCheckPermission("education:attendance:my")
    @GetMapping("/my")
    public R<List<EduAttendanceVo>> my(@RequestParam(required = false) Long courseId) {
        return R.ok(attendanceService.myRecords(courseId));
    }

    /**
     * 课程出勤统计
     */
    @SaCheckPermission("education:attendance:list")
    @GetMapping("/stats")
    public R<Map<String, Object>> stats(@RequestParam Long courseId) {
        return R.ok(attendanceService.stats(courseId));
    }
}
