package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.vo.EduRiskFlagVo;

import java.util.List;
import java.util.Map;

/** 导师学业关注（E1）与院系督导总览（E2） */
public interface IEduAdvisorService {

    /** 我指导的学生列表（含学业摘要） */
    List<Map<String, Object>> myStudents();

    /** 分配指导学生 */
    Boolean assign(List<Long> studentIds, String relationType);

    /** 解除指导关系 */
    Boolean unassign(Long studentId);

    /** 单个学生学业详情（给导师看） */
    Map<String, Object> studentDetail(Long studentId);

    /** 督导总览：按课程统计学生数、预警数、缺勤数、待复盘数 */
    List<Map<String, Object>> overview();

    /** 运行一次预警扫描，返回新增预警数 */
    Integer detectRisks();

    /** 预警列表 */
    TableDataInfo<EduRiskFlagVo> risks(Integer status, PageQuery pageQuery);

    /** 处理预警：1 已约谈 / 2 已解除 */
    Boolean handleRisk(Long id, Integer status);
}
