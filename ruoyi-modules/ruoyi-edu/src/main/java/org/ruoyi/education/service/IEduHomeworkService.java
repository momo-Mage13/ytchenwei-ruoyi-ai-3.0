package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduCodeSubmitBo;
import org.ruoyi.education.domain.bo.EduHomeworkBo;
import org.ruoyi.education.domain.bo.EduReviewBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.domain.vo.EduHomeworkVo;

import java.util.List;
import java.util.Map;

/**
 * 编程作业服务：教师发布/批阅 + 学生提交，统一走判分管线进档案
 */
public interface IEduHomeworkService {

    TableDataInfo<EduHomeworkVo> queryPageList(EduHomeworkBo bo, PageQuery pageQuery);

    EduHomeworkVo queryById(Long id);

    Boolean insertByBo(EduHomeworkBo bo);

    Boolean updateByBo(EduHomeworkBo bo);

    Boolean deleteWithValidByIds(List<Long> ids);

    /** 发布（0草稿→1已发布） */
    Boolean publish(Long id);

    /** 某作业的全部提交（教师批阅中心） */
    TableDataInfo<EduCodeSubmissionVo> submissions(Long homeworkId, PageQuery pageQuery);

    /** 教师批阅 */
    Boolean review(EduReviewBo bo);

    /** 学生：我的作业列表（含提交状态摘要） */
    List<Map<String, Object>> myList(Long courseId);

    /** 学生：提交作业 */
    EduCodeSubmissionVo submit(EduCodeSubmitBo bo);

    /** 学生：某作业我的提交记录 */
    List<EduCodeSubmissionVo> mySubmissions(Long homeworkId);
}
