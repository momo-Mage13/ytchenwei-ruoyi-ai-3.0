package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduPlanReview;
import org.ruoyi.education.domain.EduStudyPlan;
import org.ruoyi.education.domain.bo.EduPlanReviewBo;
import org.ruoyi.education.domain.bo.EduStudyPlanBo;
import org.ruoyi.education.domain.vo.EduStudyPlanVo;
import org.ruoyi.education.mapper.EduPlanReviewMapper;
import org.ruoyi.education.mapper.EduStudyPlanMapper;
import org.ruoyi.education.service.IEduStudyPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/** 自主学习计划与阶段复盘 */
@RequiredArgsConstructor
@Service
public class EduStudyPlanServiceImpl implements IEduStudyPlanService {

    private final EduStudyPlanMapper planMapper;
    private final EduPlanReviewMapper reviewMapper;

    @Override
    public TableDataInfo<EduStudyPlanVo> myPage(Integer status, PageQuery pageQuery) {
        Page<EduStudyPlanVo> page = planMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduStudyPlan.class)
                .eq(EduStudyPlan::getStudentId, LoginHelper.getUserId())
                .eq(status != null, EduStudyPlan::getStatus, status)
                .orderByDesc(EduStudyPlan::getId));
        for (EduStudyPlanVo vo : page.getRecords()) {
            Long c = reviewMapper.selectCount(
                Wrappers.lambdaQuery(EduPlanReview.class).eq(EduPlanReview::getPlanId, vo.getId()));
            vo.setReviewCount(c == null ? 0 : c.intValue());
        }
        return TableDataInfo.build(page);
    }

    @Override
    public Boolean add(EduStudyPlanBo bo) {
        EduStudyPlan plan = MapstructUtils.convert(bo, EduStudyPlan.class);
        plan.setStudentId(LoginHelper.getUserId());
        if (plan.getStatus() == null) {
            plan.setStatus(0);
        }
        return planMapper.insert(plan) > 0;
    }

    @Override
    public Boolean update(EduStudyPlanBo bo) {
        EduStudyPlan plan = requireOwn(bo.getId());
        plan.setTitle(bo.getTitle());
        plan.setTargetDesc(bo.getTargetDesc());
        plan.setCourseId(bo.getCourseId());
        plan.setPlanStart(bo.getPlanStart());
        plan.setPlanEnd(bo.getPlanEnd());
        plan.setStatus(bo.getStatus());
        return planMapper.updateById(plan) > 0;
    }

    @Override
    public Boolean changeStatus(Long id, Integer status) {
        EduStudyPlan plan = requireOwn(id);
        plan.setStatus(status);
        return planMapper.updateById(plan) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteByIds(List<Long> ids) {
        for (Long id : ids) {
            requireOwn(id);
        }
        reviewMapper.delete(Wrappers.lambdaQuery(EduPlanReview.class).in(EduPlanReview::getPlanId, ids));
        return planMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean addReview(EduPlanReviewBo bo) {
        EduStudyPlan plan = requireOwn(bo.getPlanId());
        EduPlanReview review = new EduPlanReview();
        review.setPlanId(plan.getId());
        review.setStudentId(LoginHelper.getUserId());
        review.setCourseId(plan.getCourseId());
        review.setPeriodLabel(bo.getPeriodLabel());
        review.setSummary(bo.getSummary());
        review.setAchievement(bo.getAchievement());
        review.setNextFocus(bo.getNextFocus());
        review.setReviewTime(new Date());
        return reviewMapper.insert(review) > 0;
    }

    @Override
    public List<EduPlanReview> reviews(Long planId) {
        requireOwn(planId);
        return reviewMapper.selectList(
            Wrappers.lambdaQuery(EduPlanReview.class)
                .eq(EduPlanReview::getPlanId, planId)
                .orderByDesc(EduPlanReview::getReviewTime));
    }

    private EduStudyPlan requireOwn(Long id) {
        EduStudyPlan plan = planMapper.selectById(id);
        if (plan == null || !Objects.equals(plan.getStudentId(), LoginHelper.getUserId())) {
            throw new ServiceException("学习计划不存在或无权访问");
        }
        return plan;
    }
}
