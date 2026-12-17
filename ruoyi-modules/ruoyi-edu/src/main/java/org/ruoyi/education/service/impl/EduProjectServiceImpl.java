package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduDeliverable;
import org.ruoyi.education.domain.EduPeerReview;
import org.ruoyi.education.domain.EduPeerReviewItem;
import org.ruoyi.education.domain.EduProject;
import org.ruoyi.education.domain.EduProjectMember;
import org.ruoyi.education.domain.bo.EduDeliverableBo;
import org.ruoyi.education.domain.bo.EduPeerReviewBo;
import org.ruoyi.education.domain.bo.EduProjectBo;
import org.ruoyi.education.domain.vo.EduDeliverableVo;
import org.ruoyi.education.domain.vo.EduPeerReviewVo;
import org.ruoyi.education.domain.vo.EduProjectMemberVo;
import org.ruoyi.education.domain.vo.EduProjectVo;
import org.ruoyi.education.mapper.EduDeliverableMapper;
import org.ruoyi.education.mapper.EduPeerReviewItemMapper;
import org.ruoyi.education.mapper.EduPeerReviewMapper;
import org.ruoyi.education.mapper.EduProjectMapper;
import org.ruoyi.education.mapper.EduProjectMemberMapper;
import org.ruoyi.education.service.IEduProjectService;
import org.ruoyi.system.domain.EduCourse;
import org.ruoyi.system.domain.SysUser;
import org.ruoyi.system.mapper.EduCourseMapper;
import org.ruoyi.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 课程项目：团队 / 成果 / 同伴评审 */
@RequiredArgsConstructor
@Service
public class EduProjectServiceImpl implements IEduProjectService {

    private final EduProjectMapper projectMapper;
    private final EduProjectMemberMapper memberMapper;
    private final EduDeliverableMapper deliverableMapper;
    private final EduPeerReviewMapper reviewMapper;
    private final EduPeerReviewItemMapper reviewItemMapper;
    private final EduCourseMapper courseMapper;
    private final SysUserMapper sysUserMapper;

    // ================= 项目 =================

    @Override
    public TableDataInfo<EduProjectVo> page(Long courseId, Integer status, PageQuery pageQuery) {
        Page<EduProjectVo> page = projectMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduProject.class)
                .eq(courseId != null, EduProject::getCourseId, courseId)
                .eq(status != null, EduProject::getStatus, status)
                .orderByDesc(EduProject::getId));
        Long me = LoginHelper.getUserId();
        for (EduProjectVo vo : page.getRecords()) {
            vo.setMemberCount(countMembers(vo.getId()).intValue());
            Long d = deliverableMapper.selectCount(
                Wrappers.lambdaQuery(EduDeliverable.class).eq(EduDeliverable::getProjectId, vo.getId()));
            vo.setDeliverableCount(d == null ? 0 : d.intValue());
            EduProjectMember mine = memberMapper.selectOne(
                Wrappers.lambdaQuery(EduProjectMember.class)
                    .eq(EduProjectMember::getProjectId, vo.getId())
                    .eq(EduProjectMember::getStudentId, me));
            vo.setJoined(mine != null);
            vo.setMyRole(mine == null ? null : mine.getRole());
            if (vo.getCourseId() != null) {
                EduCourse c = courseMapper.selectById(vo.getCourseId());
                vo.setCourseName(c == null ? null : c.getCourseName());
            }
        }
        return TableDataInfo.build(page);
    }

    @Override
    public Map<String, Object> detail(Long projectId) {
        EduProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new ServiceException("项目不存在");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", project.getId());
        data.put("courseId", project.getCourseId());
        data.put("name", project.getName());
        data.put("description", project.getDescription());
        data.put("requirement", project.getRequirement());
        data.put("startTime", project.getStartTime());
        data.put("deadline", project.getDeadline());
        data.put("status", project.getStatus());
        data.put("members", members(projectId));
        Long me = LoginHelper.getUserId();
        EduProjectMember mine = memberMapper.selectOne(
            Wrappers.lambdaQuery(EduProjectMember.class)
                .eq(EduProjectMember::getProjectId, projectId)
                .eq(EduProjectMember::getStudentId, me));
        data.put("myRole", mine == null ? null : mine.getRole());
        data.put("myContribution", mine == null ? null : mine.getContributionDesc());
        data.put("joined", mine != null);
        PageQuery pq = new PageQuery();
        pq.setPageNum(1);
        pq.setPageSize(100);
        data.put("deliverables", deliverables(projectId, false, pq).getRows());
        return data;
    }

    @Override
    public Boolean add(EduProjectBo bo) {
        EduProject project = new EduProject();
        project.setCourseId(bo.getCourseId());
        project.setTeacherId(LoginHelper.getUserId());
        project.setName(bo.getName());
        project.setDescription(bo.getDescription());
        project.setRequirement(bo.getRequirement());
        project.setStartTime(bo.getStartTime());
        project.setDeadline(bo.getDeadline());
        project.setStatus(bo.getStatus() == null ? 0 : bo.getStatus());
        return projectMapper.insert(project) > 0;
    }

    @Override
    public Boolean update(EduProjectBo bo) {
        EduProject project = projectMapper.selectById(bo.getId());
        if (project == null) {
            throw new ServiceException("项目不存在");
        }
        project.setName(bo.getName());
        project.setDescription(bo.getDescription());
        project.setRequirement(bo.getRequirement());
        project.setStartTime(bo.getStartTime());
        project.setDeadline(bo.getDeadline());
        project.setStatus(bo.getStatus());
        return projectMapper.updateById(project) > 0;
    }

    // ================= 团队 =================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteByIds(List<Long> ids) {
        String idCsv = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        reviewItemMapper.delete(Wrappers.lambdaQuery(EduPeerReviewItem.class)
            .inSql(EduPeerReviewItem::getReviewId,
                "SELECT id FROM edu_peer_review WHERE project_id IN (" + idCsv + ")"));
        reviewMapper.delete(Wrappers.lambdaQuery(EduPeerReview.class).in(EduPeerReview::getProjectId, ids));
        deliverableMapper.delete(Wrappers.lambdaQuery(EduDeliverable.class).in(EduDeliverable::getProjectId, ids));
        memberMapper.delete(Wrappers.lambdaQuery(EduProjectMember.class).in(EduProjectMember::getProjectId, ids));
        return projectMapper.deleteByIds(ids) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean join(Long projectId) {
        EduProject project = requireProject(projectId);
        if (!Objects.equals(project.getStatus(), 0)) {
            throw new ServiceException("项目不在招募阶段");
        }
        Long me = LoginHelper.getUserId();
        if (isMember(projectId, me)) {
            throw new ServiceException("你已在该团队中");
        }
        Long count = countMembers(projectId);
        EduProjectMember member = new EduProjectMember();
        member.setProjectId(projectId);
        member.setStudentId(me);
        member.setRole(count == 0 ? "leader" : "member");
        member.setJoinTime(new Date());
        return memberMapper.insert(member) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean leave(Long projectId) {
        Long me = LoginHelper.getUserId();
        EduProjectMember member = requireMember(projectId, me);
        if ("leader".equals(member.getRole()) && countMembers(projectId) > 1) {
            throw new ServiceException("组长需先移交负责人后再退出");
        }
        return memberMapper.deleteById(member.getId()) > 0;
    }

    @Override
    public Boolean updateContribution(Long projectId, String contributionDesc) {
        EduProjectMember member = requireMember(projectId, LoginHelper.getUserId());
        member.setContributionDesc(contributionDesc);
        return memberMapper.updateById(member) > 0;
    }

    @Override
    public List<EduProjectMemberVo> members(Long projectId) {
        List<EduProjectMember> list = memberMapper.selectList(
            Wrappers.lambdaQuery(EduProjectMember.class)
                .eq(EduProjectMember::getProjectId, projectId)
                .orderByAsc(EduProjectMember::getJoinTime));
        if (list.isEmpty()) {
            return List.of();
        }
        Map<Long, String> names = namesOf(list.stream()
            .map(EduProjectMember::getStudentId).collect(Collectors.toSet()));
        List<EduProjectMemberVo> result = new ArrayList<>();
        for (EduProjectMember m : list) {
            EduProjectMemberVo vo = new EduProjectMemberVo();
            vo.setId(m.getId());
            vo.setProjectId(m.getProjectId());
            vo.setStudentId(m.getStudentId());
            vo.setRole(m.getRole());
            vo.setContributionDesc(m.getContributionDesc());
            vo.setJoinTime(m.getJoinTime());
            vo.setStudentName(names.getOrDefault(m.getStudentId(), "同学"));
            result.add(vo);
        }
        return result;
    }

    // ================= 成果 =================

    @Override
    public Boolean addDeliverable(EduDeliverableBo bo) {
        requireMember(bo.getProjectId(), LoginHelper.getUserId());
        EduDeliverable d = new EduDeliverable();
        d.setProjectId(bo.getProjectId());
        d.setStudentId(LoginHelper.getUserId());
        d.setTitle(bo.getTitle());
        d.setDeliverableType(bo.getDeliverableType() == null ? "work" : bo.getDeliverableType());
        d.setAttachmentId(bo.getAttachmentId());
        d.setDescription(bo.getDescription());
        d.setVisibility(bo.getVisibility() == null ? 0 : bo.getVisibility());
        d.setCreateTime(new Date());
        return deliverableMapper.insert(d) > 0;
    }

    @Override
    public TableDataInfo<EduDeliverableVo> deliverables(Long projectId, Boolean publicOnly, PageQuery pageQuery) {
        Page<EduDeliverableVo> page = deliverableMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduDeliverable.class)
                .eq(projectId != null, EduDeliverable::getProjectId, projectId)
                .eq(Boolean.TRUE.equals(publicOnly), EduDeliverable::getVisibility, 1)
                .orderByDesc(EduDeliverable::getId));
        Set<Long> userIds = page.getRecords().stream()
            .map(EduDeliverableVo::getStudentId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> names = namesOf(userIds);
        Set<Long> projectIds = page.getRecords().stream()
            .map(EduDeliverableVo::getProjectId).collect(Collectors.toSet());
        Map<Long, String> projectNames = projectIds.isEmpty() ? Map.of()
            : projectMapper.selectByIds(projectIds).stream()
                .collect(Collectors.toMap(EduProject::getId, EduProject::getName, (a, b) -> a));
        for (EduDeliverableVo vo : page.getRecords()) {
            vo.setStudentName(names.getOrDefault(vo.getStudentId(), "同学"));
            vo.setProjectName(projectNames.get(vo.getProjectId()));
            List<EduPeerReview> reviews = reviewMapper.selectList(
                Wrappers.lambdaQuery(EduPeerReview.class)
                    .eq(EduPeerReview::getDeliverableId, vo.getId())
                    .isNotNull(EduPeerReview::getOverallScore));
            if (!reviews.isEmpty()) {
                double avg = reviews.stream().mapToDouble(r -> r.getOverallScore().doubleValue()).average().orElse(0);
                vo.setAvgScore(java.math.BigDecimal.valueOf(avg).setScale(2, java.math.RoundingMode.HALF_UP));
            }
        }
        return TableDataInfo.build(page);
    }

    // ================= 同伴评审 =================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean submitReview(EduPeerReviewBo bo) {
        Long me = LoginHelper.getUserId();
        requireMember(bo.getProjectId(), me);
        if (Objects.equals(bo.getRevieweeId(), me)) {
            throw new ServiceException("不能评审自己");
        }
        requireMember(bo.getProjectId(), bo.getRevieweeId());
        EduPeerReview review = new EduPeerReview();
        review.setProjectId(bo.getProjectId());
        review.setReviewerId(me);
        review.setRevieweeId(bo.getRevieweeId());
        review.setDeliverableId(bo.getDeliverableId());
        review.setOverallScore(bo.getOverallScore());
        review.setComment(bo.getComment());
        review.setStatus(1);
        review.setCreateTime(new Date());
        boolean ok = reviewMapper.insert(review) > 0;
        if (ok && bo.getItems() != null) {
            for (EduPeerReviewBo.Item item : bo.getItems()) {
                EduPeerReviewItem it = new EduPeerReviewItem();
                it.setReviewId(review.getId());
                it.setCriterion(item.getCriterion());
                it.setScore(item.getScore());
                it.setComment(item.getComment());
                reviewItemMapper.insert(it);
            }
        }
        return ok;
    }

    @Override
    public TableDataInfo<EduPeerReviewVo> myReviews(Boolean given, PageQuery pageQuery) {
        Long me = LoginHelper.getUserId();
        Page<EduPeerReviewVo> page = reviewMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduPeerReview.class)
                .eq(Boolean.TRUE.equals(given), EduPeerReview::getReviewerId, me)
                .eq(!Boolean.TRUE.equals(given), EduPeerReview::getRevieweeId, me)
                .orderByDesc(EduPeerReview::getId));
        Set<Long> userIds = page.getRecords().stream()
            .flatMap(v -> java.util.stream.Stream.of(v.getReviewerId(), v.getRevieweeId()))
            .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> names = namesOf(userIds);
        Set<Long> projectIds = page.getRecords().stream()
            .map(EduPeerReviewVo::getProjectId).collect(Collectors.toSet());
        Map<Long, String> projectNames = projectIds.isEmpty() ? Map.of()
            : projectMapper.selectByIds(projectIds).stream()
                .collect(Collectors.toMap(EduProject::getId, EduProject::getName, (a, b) -> a));
        Set<Long> deliverableIds = page.getRecords().stream()
            .map(EduPeerReviewVo::getDeliverableId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> deliverableTitles = deliverableIds.isEmpty() ? Map.of()
            : deliverableMapper.selectByIds(deliverableIds).stream()
                .collect(Collectors.toMap(EduDeliverable::getId, EduDeliverable::getTitle, (a, b) -> a));
        for (EduPeerReviewVo vo : page.getRecords()) {
            vo.setReviewerName(names.getOrDefault(vo.getReviewerId(), "同学"));
            vo.setRevieweeName(names.getOrDefault(vo.getRevieweeId(), "同学"));
            vo.setProjectName(projectNames.get(vo.getProjectId()));
            vo.setDeliverableTitle(deliverableTitles.get(vo.getDeliverableId()));
            List<EduPeerReviewItem> items = reviewItemMapper.selectList(
                Wrappers.lambdaQuery(EduPeerReviewItem.class).eq(EduPeerReviewItem::getReviewId, vo.getId()));
            List<EduPeerReviewVo.Item> list = new ArrayList<>();
            for (EduPeerReviewItem it : items) {
                EduPeerReviewVo.Item item = new EduPeerReviewVo.Item();
                item.setCriterion(it.getCriterion());
                item.setScore(it.getScore());
                item.setComment(it.getComment());
                list.add(item);
            }
            vo.setItems(list);
        }
        return TableDataInfo.build(page);
    }

    // ================= 督导总览 =================

    @Override
    public List<Map<String, Object>> overview() {
        List<EduProject> projects = projectMapper.selectList(Wrappers.lambdaQuery(EduProject.class));
        Map<Long, List<EduProject>> byCourse = projects.stream()
            .collect(Collectors.groupingBy(EduProject::getCourseId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, List<EduProject>> e : byCourse.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            EduCourse c = courseMapper.selectById(e.getKey());
            row.put("courseId", e.getKey());
            row.put("courseName", c == null ? "未知课程" : c.getCourseName());
            row.put("projectCount", e.getValue().size());
            row.put("recruiting", e.getValue().stream().filter(p -> Objects.equals(p.getStatus(), 0)).count());
            row.put("running", e.getValue().stream().filter(p -> Objects.equals(p.getStatus(), 1)).count());
            row.put("closed", e.getValue().stream().filter(p -> Objects.equals(p.getStatus(), 2)).count());
            List<Long> pIds = e.getValue().stream().map(EduProject::getId).toList();
            Long dCount = pIds.isEmpty() ? 0
                : deliverableMapper.selectCount(Wrappers.lambdaQuery(EduDeliverable.class).in(EduDeliverable::getProjectId, pIds));
            row.put("deliverableCount", dCount == null ? 0 : dCount);
            List<EduPeerReview> reviews = pIds.isEmpty() ? List.of()
                : reviewMapper.selectList(Wrappers.lambdaQuery(EduPeerReview.class)
                    .in(EduPeerReview::getProjectId, pIds).isNotNull(EduPeerReview::getOverallScore));
            row.put("reviewCount", reviews.size());
            row.put("avgScore", reviews.isEmpty() ? null
                : java.math.BigDecimal.valueOf(reviews.stream().mapToDouble(r -> r.getOverallScore().doubleValue()).average().orElse(0))
                    .setScale(2, java.math.RoundingMode.HALF_UP));
            result.add(row);
        }
        return result;
    }

    // ================= 私有 =================

    private EduProject requireProject(Long id) {
        EduProject p = projectMapper.selectById(id);
        if (p == null) {
            throw new ServiceException("项目不存在");
        }
        return p;
    }

    private EduProjectMember requireMember(Long projectId, Long studentId) {
        EduProjectMember m = memberMapper.selectOne(
            Wrappers.lambdaQuery(EduProjectMember.class)
                .eq(EduProjectMember::getProjectId, projectId)
                .eq(EduProjectMember::getStudentId, studentId));
        if (m == null) {
            throw new ServiceException("你不在该团队成员中");
        }
        return m;
    }

    private boolean isMember(Long projectId, Long studentId) {
        return memberMapper.exists(
            Wrappers.lambdaQuery(EduProjectMember.class)
                .eq(EduProjectMember::getProjectId, projectId)
                .eq(EduProjectMember::getStudentId, studentId));
    }

    private Long countMembers(Long projectId) {
        Long c = memberMapper.selectCount(
            Wrappers.lambdaQuery(EduProjectMember.class).eq(EduProjectMember::getProjectId, projectId));
        return c == null ? 0 : c;
    }

    private Map<Long, String> namesOf(Set<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return sysUserMapper.selectByIds(userIds).stream()
            .collect(Collectors.toMap(SysUser::getUserId, SysUser::getNickName, (a, b) -> a));
    }
}
