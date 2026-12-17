package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduPlanReview;
import org.ruoyi.education.domain.bo.EduPlanReviewBo;
import org.ruoyi.education.domain.bo.EduStudyPlanBo;
import org.ruoyi.education.domain.vo.EduStudyPlanVo;

import java.util.List;

/** 自主学习计划与阶段复盘 */
public interface IEduStudyPlanService {

    TableDataInfo<EduStudyPlanVo> myPage(Integer status, PageQuery pageQuery);

    Boolean add(EduStudyPlanBo bo);

    Boolean update(EduStudyPlanBo bo);

    Boolean changeStatus(Long id, Integer status);

    Boolean deleteByIds(List<Long> ids);

    Boolean addReview(EduPlanReviewBo bo);

    List<EduPlanReview> reviews(Long planId);
}
