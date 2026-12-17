package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduDeliverableBo;
import org.ruoyi.education.domain.bo.EduPeerReviewBo;
import org.ruoyi.education.domain.bo.EduProjectBo;
import org.ruoyi.education.domain.vo.EduDeliverableVo;
import org.ruoyi.education.domain.vo.EduPeerReviewVo;
import org.ruoyi.education.domain.vo.EduProjectMemberVo;
import org.ruoyi.education.domain.vo.EduProjectVo;

import java.util.List;
import java.util.Map;

/** 课程项目：团队 / 成果 / 同伴评审 */
public interface IEduProjectService {

    TableDataInfo<EduProjectVo> page(Long courseId, Integer status, PageQuery pageQuery);

    Map<String, Object> detail(Long projectId);

    Boolean add(EduProjectBo bo);

    Boolean update(EduProjectBo bo);

    Boolean deleteByIds(List<Long> ids);

    Boolean join(Long projectId);

    Boolean leave(Long projectId);

    Boolean updateContribution(Long projectId, String contributionDesc);

    List<EduProjectMemberVo> members(Long projectId);

    Boolean addDeliverable(EduDeliverableBo bo);

    TableDataInfo<EduDeliverableVo> deliverables(Long projectId, Boolean publicOnly, PageQuery pageQuery);

    Boolean submitReview(EduPeerReviewBo bo);

    TableDataInfo<EduPeerReviewVo> myReviews(Boolean given, PageQuery pageQuery);

    /** 督导总览：各课程项目数、成果数、评审均分 */
    List<Map<String, Object>> overview();
}
