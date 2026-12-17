package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduTopic;
import org.ruoyi.education.domain.EduTopicReply;
import org.ruoyi.education.domain.bo.EduTopicBo;
import org.ruoyi.education.domain.bo.EduTopicReplyBo;
import org.ruoyi.education.domain.vo.EduTopicReplyVo;
import org.ruoyi.education.domain.vo.EduTopicVo;
import org.ruoyi.education.mapper.EduTopicMapper;
import org.ruoyi.education.mapper.EduTopicReplyMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduTopicService;
import org.ruoyi.system.domain.SysUser;
import org.ruoyi.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 课程研讨与互助答疑 Service 业务层处理
 */
@RequiredArgsConstructor
@Service
public class EduTopicServiceImpl implements IEduTopicService {

    private final EduTopicMapper topicMapper;
    private final EduTopicReplyMapper replyMapper;
    private final IEduEnrollmentService enrollmentService;
    private final SysUserMapper sysUserMapper;

    @Override
    public TableDataInfo<EduTopicVo> queryPageList(Long courseId, Integer status, PageQuery pageQuery) {
        LambdaQueryWrapper<EduTopic> lqw = Wrappers.lambdaQuery(EduTopic.class)
            .eq(status != null, EduTopic::getStatus, status)
            .orderByDesc(EduTopic::getId);
        if (courseId != null) {
            lqw.eq(EduTopic::getCourseId, courseId);
        } else {
            List<Long> courseIds = enrollmentService.myCourseIds();
            if (!courseIds.isEmpty()) {
                lqw.in(EduTopic::getCourseId, courseIds);
            }
        }
        Page<EduTopicVo> page = topicMapper.selectVoPage(pageQuery.build(), lqw);
        fillNames(page.getRecords());
        return TableDataInfo.build(page);
    }

    @Override
    public TableDataInfo<EduTopicVo> myPage(PageQuery pageQuery) {
        Page<EduTopicVo> page = topicMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduTopic.class)
                .eq(EduTopic::getStudentId, LoginHelper.getUserId())
                .orderByDesc(EduTopic::getId));
        fillNames(page.getRecords());
        return TableDataInfo.build(page);
    }

    @Override
    public Boolean add(EduTopicBo bo) {
        EduTopic topic = MapstructUtils.convert(bo, EduTopic.class);
        topic.setStudentId(LoginHelper.getUserId());
        topic.setStatus(0);
        topic.setReplyCount(0);
        return topicMapper.insert(topic) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reply(EduTopicReplyBo bo) {
        EduTopic topic = topicMapper.selectById(bo.getTopicId());
        if (topic == null) {
            throw new ServiceException("议题不存在");
        }
        if (Objects.equals(topic.getStatus(), 2)) {
            throw new ServiceException("议题已关闭，无法回复");
        }
        Long userId = LoginHelper.getUserId();
        boolean isStudent = !enrollmentService.myCourseIds().isEmpty();
        EduTopicReply reply = new EduTopicReply();
        reply.setTopicId(bo.getTopicId());
        reply.setReplierId(userId);
        reply.setReplierRole(isStudent ? "student" : "teacher");
        reply.setContent(bo.getContent());
        reply.setIsAdopted(0);
        reply.setCreateTime(new Date());
        boolean ok = replyMapper.insert(reply) > 0;
        if (ok) {
            topic.setReplyCount((topic.getReplyCount() == null ? 0 : topic.getReplyCount()) + 1);
            topicMapper.updateById(topic);
        }
        return ok;
    }

    @Override
    public List<EduTopicReplyVo> replies(Long topicId) {
        List<EduTopicReplyVo> list = replyMapper.selectVoList(
            Wrappers.lambdaQuery(EduTopicReply.class)
                .eq(EduTopicReply::getTopicId, topicId)
                .orderByAsc(EduTopicReply::getCreateTime));
        Set<Long> userIds = list.stream()
            .map(EduTopicReplyVo::getReplierId)
            .filter(id -> id != null && id > 0)
            .collect(Collectors.toSet());
        Map<Long, String> names = userIds.isEmpty() ? Map.of()
            : sysUserMapper.selectByIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getUserId, SysUser::getNickName, (a, b) -> a));
        for (EduTopicReplyVo vo : list) {
            if ("ai".equals(vo.getReplierRole())) {
                vo.setReplierName("AI 助教");
            } else if ("teacher".equals(vo.getReplierRole())) {
                vo.setReplierName(Objects.requireNonNullElse(names.get(vo.getReplierId()), "教师"));
            } else {
                vo.setReplierName(Objects.requireNonNullElse(names.get(vo.getReplierId()), "同学"));
            }
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean adopt(Long replyId) {
        EduTopicReply reply = replyMapper.selectById(replyId);
        if (reply == null) {
            throw new ServiceException("回复不存在");
        }
        reply.setIsAdopted(1);
        boolean ok = replyMapper.updateById(reply) > 0;
        if (ok) {
            EduTopic topic = new EduTopic();
            topic.setId(reply.getTopicId());
            topic.setStatus(1);
            topicMapper.updateById(topic);
        }
        return ok;
    }

    @Override
    public Boolean close(Long topicId) {
        EduTopic topic = topicMapper.selectById(topicId);
        if (topic == null) {
            throw new ServiceException("议题不存在");
        }
        topic.setStatus(2);
        return topicMapper.updateById(topic) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteByIds(List<Long> ids) {
        Long userId = LoginHelper.getUserId();
        for (Long id : ids) {
            EduTopic topic = topicMapper.selectById(id);
            if (topic != null && !Objects.equals(topic.getStudentId(), userId)) {
                throw new ServiceException("只能删除本人发起的议题");
            }
        }
        replyMapper.delete(Wrappers.lambdaQuery(EduTopicReply.class).in(EduTopicReply::getTopicId, ids));
        return topicMapper.deleteByIds(ids) > 0;
    }

    private void fillNames(List<EduTopicVo> records) {
        Set<Long> userIds = records.stream()
            .map(EduTopicVo::getStudentId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> names = userIds.isEmpty() ? Map.of()
            : sysUserMapper.selectByIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getUserId, SysUser::getNickName, (a, b) -> a));
        for (EduTopicVo vo : records) {
            if (Objects.equals(vo.getAnonymous(), 1)) {
                vo.setStudentName("匿名同学");
            } else {
                vo.setStudentName(names.getOrDefault(vo.getStudentId(), "同学"));
            }
        }
    }
}
