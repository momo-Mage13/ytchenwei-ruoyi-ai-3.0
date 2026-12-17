package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduKnowledgePoint;
import org.ruoyi.education.domain.EduReviewItem;
import org.ruoyi.education.domain.bo.EduReviewItemBo;
import org.ruoyi.education.domain.vo.EduReviewItemVo;
import org.ruoyi.education.mapper.EduKnowledgePointMapper;
import org.ruoyi.education.mapper.EduReviewItemMapper;
import org.ruoyi.education.service.IEduReviewItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 学习复盘条目 Service 业务层处理
 */
@RequiredArgsConstructor
@Service
public class EduReviewItemServiceImpl extends ServiceImpl<EduReviewItemMapper, EduReviewItem>
    implements IEduReviewItemService {

    private final EduKnowledgePointMapper knowledgePointMapper;

    @Override
    public TableDataInfo<EduReviewItemVo> queryPageList(EduReviewItemBo bo, PageQuery pageQuery) {
        Page<EduReviewItemVo> page = baseMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        return TableDataInfo.build(page);
    }

    @Override
    public EduReviewItemVo queryById(Long id) {
        EduReviewItemVo vo = baseMapper.selectVoById(id);
        if (vo == null) {
            throw new ServiceException("复盘条目不存在");
        }
        assertOwner(vo.getStudentId());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(EduReviewItemBo bo) {
        EduReviewItem item = MapstructUtils.convert(bo, EduReviewItem.class);
        item.setStudentId(LoginHelper.getUserId());
        if (item.getStatus() == null) {
            item.setStatus(0);
        }
        return baseMapper.insert(item) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(EduReviewItemBo bo) {
        EduReviewItem exist = baseMapper.selectById(bo.getId());
        if (exist == null) {
            throw new ServiceException("复盘条目不存在");
        }
        assertOwner(exist.getStudentId());
        // 仅允许修正解析与答案，归属与来源不可改
        exist.setAnalysis(bo.getAnalysis());
        exist.setCorrectAnswer(bo.getCorrectAnswer());
        exist.setWrongAnswer(bo.getWrongAnswer());
        return baseMapper.updateById(exist) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean master(Long id) {
        EduReviewItem exist = baseMapper.selectById(id);
        if (exist == null) {
            throw new ServiceException("复盘条目不存在");
        }
        assertOwner(exist.getStudentId());
        exist.setStatus(1);
        exist.setMasteredTime(new Date());
        return baseMapper.updateById(exist) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        List<EduReviewItem> items = baseMapper.selectList(
            Wrappers.lambdaQuery(EduReviewItem.class).in(EduReviewItem::getId, ids));
        items.forEach(item -> assertOwner(item.getStudentId()));
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Map<String, Object> myStats() {
        Long userId = LoginHelper.getUserId();
        List<EduReviewItem> items = baseMapper.selectList(
            Wrappers.lambdaQuery(EduReviewItem.class).eq(EduReviewItem::getStudentId, userId));

        Map<String, Object> stats = new LinkedHashMap<>();
        long mastered = items.stream().filter(i -> Objects.equals(i.getStatus(), 1)).count();
        stats.put("total", items.size());
        stats.put("mastered", mastered);
        stats.put("pending", items.size() - mastered);
        stats.put("masteryRate", items.isEmpty() ? 0
            : Math.round(mastered * 1000.0 / items.size()) / 10.0);

        Map<String, Long> bySource = items.stream()
            .filter(i -> i.getSourceType() != null)
            .collect(Collectors.groupingBy(EduReviewItem::getSourceType, Collectors.counting()));
        stats.put("bySource", bySource);

        // 按知识点归组，暴露薄弱点
        Map<Long, List<EduReviewItem>> byKp = items.stream()
            .filter(i -> i.getKnowledgePointId() != null)
            .collect(Collectors.groupingBy(EduReviewItem::getKnowledgePointId));
        List<Map<String, Object>> weakPoints = new ArrayList<>();
        byKp.forEach((kpId, list) -> {
            long kpMastered = list.stream().filter(i -> Objects.equals(i.getStatus(), 1)).count();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("knowledgePointId", kpId);
            row.put("knowledgePointName", resolveKpName(kpId));
            row.put("total", list.size());
            row.put("mastered", kpMastered);
            row.put("pending", list.size() - kpMastered);
            weakPoints.add(row);
        });
        weakPoints.sort((a, b) -> Long.compare((long) b.get("pending"), (long) a.get("pending")));
        stats.put("weakPoints", weakPoints);
        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoArchive(Long courseId, String sourceType, Long sourceId, Long knowledgePointId,
                            String wrongAnswer, String correctAnswer, String analysis) {
        Long userId = LoginHelper.getUserId();
        Long pending = baseMapper.selectCount(
            Wrappers.lambdaQuery(EduReviewItem.class)
                .eq(EduReviewItem::getStudentId, userId)
                .eq(EduReviewItem::getSourceType, sourceType)
                .eq(EduReviewItem::getSourceId, sourceId)
                .eq(EduReviewItem::getStatus, 0));
        if (pending != null && pending > 0) {
            // 已存在待补强记录，避免同一道题反复归档
            return;
        }
        EduReviewItem item = new EduReviewItem();
        item.setStudentId(userId);
        item.setCourseId(courseId);
        item.setSourceType(sourceType);
        item.setSourceId(sourceId);
        item.setKnowledgePointId(knowledgePointId);
        item.setWrongAnswer(StringUtils.substring(wrongAnswer, 0, 500));
        item.setCorrectAnswer(StringUtils.substring(correctAnswer, 0, 500));
        item.setAnalysis(analysis);
        item.setStatus(0);
        baseMapper.insert(item);
    }

    private LambdaQueryWrapper<EduReviewItem> buildQueryWrapper(EduReviewItemBo bo) {
        LambdaQueryWrapper<EduReviewItem> lqw = Wrappers.lambdaQuery(EduReviewItem.class);
        lqw.eq(EduReviewItem::getStudentId, LoginHelper.getUserId());
        lqw.eq(bo.getCourseId() != null, EduReviewItem::getCourseId, bo.getCourseId());
        lqw.eq(StringUtils.isNotBlank(bo.getSourceType()), EduReviewItem::getSourceType, bo.getSourceType());
        lqw.eq(bo.getKnowledgePointId() != null, EduReviewItem::getKnowledgePointId, bo.getKnowledgePointId());
        lqw.eq(bo.getStatus() != null, EduReviewItem::getStatus, bo.getStatus());
        lqw.orderByDesc(EduReviewItem::getCreateTime);
        return lqw;
    }

    /**
     * 越权校验：只允许操作本人数据
     */
    private void assertOwner(Long studentId) {
        if (studentId == null || !Objects.equals(studentId, LoginHelper.getUserId())) {
            throw new ServiceException("无权操作他人复盘记录");
        }
    }

    private String resolveKpName(Long kpId) {
        EduKnowledgePoint kp = knowledgePointMapper.selectById(kpId);
        return kp == null ? "未分类" : kp.getName();
    }
}
