package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduTopicBo;
import org.ruoyi.education.domain.bo.EduTopicReplyBo;
import org.ruoyi.education.domain.vo.EduTopicReplyVo;
import org.ruoyi.education.domain.vo.EduTopicVo;

import java.util.List;

/**
 * 课程研讨与互助答疑 Service 接口
 */
public interface IEduTopicService {

    /** 议题列表（学生：在修课程；教师：所授课程） */
    TableDataInfo<EduTopicVo> queryPageList(Long courseId, Integer status, PageQuery pageQuery);

    /** 我提出的议题 */
    TableDataInfo<EduTopicVo> myPage(PageQuery pageQuery);

    /** 发起议题 */
    Boolean add(EduTopicBo bo);

    /** 回复议题（学生/教师） */
    Boolean reply(EduTopicReplyBo bo);

    /** 回复列表 */
    List<EduTopicReplyVo> replies(Long topicId);

    /** 教师采纳回复 */
    Boolean adopt(Long replyId);

    /** 教师关闭议题 */
    Boolean close(Long topicId);

    /** 删除议题（发起人本人） */
    Boolean deleteByIds(List<Long> ids);
}
