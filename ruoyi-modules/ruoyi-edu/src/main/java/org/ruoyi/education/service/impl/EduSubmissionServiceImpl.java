package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.bo.EduReviewBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.mapper.EduCodeSubmissionMapper;
import org.ruoyi.education.service.IEduSubmissionService;
import org.ruoyi.system.domain.SysUser;
import org.ruoyi.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 统一提交记录：学习档案主表的公共查询与批阅
 */
@RequiredArgsConstructor
@Service
public class EduSubmissionServiceImpl extends ServiceImpl<EduCodeSubmissionMapper, EduCodeSubmission>
    implements IEduSubmissionService {

    private final SysUserMapper sysUserMapper;

    @Override
    public TableDataInfo<EduCodeSubmissionVo> pageByBiz(Integer bizType, Long bizId, Long courseId, PageQuery pageQuery) {
        Page<EduCodeSubmissionVo> page = baseMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduCodeSubmission.class)
                .eq(bizType != null, EduCodeSubmission::getBizType, bizType)
                .eq(bizId != null, EduCodeSubmission::getBizId, bizId)
                .eq(courseId != null, EduCodeSubmission::getCourseId, courseId)
                .orderByDesc(EduCodeSubmission::getSubmitTime));
        fillUserNames(page.getRecords());
        return TableDataInfo.build(page);
    }

    @Override
    public java.util.List<EduCodeSubmission> listOfUserBiz(Long userId, Integer bizType, Long bizId) {
        return baseMapper.selectList(Wrappers.lambdaQuery(EduCodeSubmission.class)
            .eq(EduCodeSubmission::getUserId, userId)
            .eq(EduCodeSubmission::getBizType, bizType)
            .eq(bizId != null, EduCodeSubmission::getBizId, bizId)
            .orderByDesc(EduCodeSubmission::getSubmitTime));
    }

    @Override
    public java.util.List<EduCodeSubmission> listOfUserCourse(Long userId, Integer bizType, Long courseId) {
        return baseMapper.selectList(Wrappers.lambdaQuery(EduCodeSubmission.class)
            .eq(EduCodeSubmission::getUserId, userId)
            .eq(bizType != null, EduCodeSubmission::getBizType, bizType)
            .eq(courseId != null, EduCodeSubmission::getCourseId, courseId)
            .orderByDesc(EduCodeSubmission::getSubmitTime));
    }

    @Override
    public EduCodeSubmissionVo detail(Long id, boolean teacherView) {
        EduCodeSubmission submission = baseMapper.selectById(id);
        if (submission == null) {
            throw new ServiceException("提交记录不存在");
        }
        if (!teacherView && !Objects.equals(submission.getUserId(), LoginHelper.getUserId())) {
            throw new ServiceException("无权查看该提交记录");
        }
        EduCodeSubmissionVo vo = MapstructUtils.convert(submission, EduCodeSubmissionVo.class);
        fillUserNames(java.util.List.of(vo));
        return vo;
    }

    @Override
    public Boolean review(EduReviewBo bo) {
        EduCodeSubmission submission = baseMapper.selectById(bo.getSubmissionId());
        if (submission == null) {
            throw new ServiceException("提交记录不存在");
        }
        submission.setTeacherScore(bo.getScore());
        submission.setTeacherComment(bo.getComment());
        submission.setStatus(EduConstants.SUBMIT_STATUS_REVIEWED);
        submission.setReviewTime(new Date());
        return baseMapper.updateById(submission) > 0;
    }

    private void fillUserNames(Collection<EduCodeSubmissionVo> vos) {
        if (vos == null || vos.isEmpty()) {
            return;
        }
        Map<Long, String> nameMap = sysUserMapper.selectByIds(
                vos.stream().map(EduCodeSubmissionVo::getUserId).filter(Objects::nonNull).collect(Collectors.toSet()))
            .stream()
            .collect(Collectors.toMap(SysUser::getUserId, SysUser::getNickName, (a, b) -> a));
        vos.forEach(vo -> vo.setUserName(nameMap.get(vo.getUserId())));
    }
}
