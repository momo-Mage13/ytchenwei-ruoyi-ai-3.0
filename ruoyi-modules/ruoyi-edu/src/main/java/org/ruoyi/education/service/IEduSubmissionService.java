package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.bo.EduReviewBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;

import java.util.List;

/**
 * 统一提交记录服务（学习档案主表；教师查询/批阅 + 各活动复用）
 */
public interface IEduSubmissionService {

    /** 按业务分页查询（教师端；自动填充学生姓名） */
    TableDataInfo<EduCodeSubmissionVo> pageByBiz(Integer bizType, Long bizId, Long courseId, PageQuery pageQuery);

    /** 学生在某业务下的全部提交（闯关/进度判断用） */
    List<EduCodeSubmission> listOfUserBiz(Long userId, Integer bizType, Long bizId);

    /** 学生在某课程某业务类型下的全部提交 */
    List<EduCodeSubmission> listOfUserCourse(Long userId, Integer bizType, Long courseId);

    /** 提交详情（教师或本人可查） */
    EduCodeSubmissionVo detail(Long id, boolean teacherView);

    /** 教师批阅（评分覆盖+评语） */
    Boolean review(EduReviewBo bo);
}
