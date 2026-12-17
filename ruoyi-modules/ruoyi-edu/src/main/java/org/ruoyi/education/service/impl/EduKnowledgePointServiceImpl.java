package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduKnowledgePoint;
import org.ruoyi.education.domain.bo.EduKnowledgePointBo;
import org.ruoyi.education.domain.vo.EduKnowledgePointVo;
import org.ruoyi.education.mapper.EduKnowledgePointMapper;
import org.ruoyi.education.service.IEduKnowledgePointService;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class EduKnowledgePointServiceImpl extends ServiceImpl<EduKnowledgePointMapper, EduKnowledgePoint>
    implements IEduKnowledgePointService {

    @Override
    public TableDataInfo<EduKnowledgePointVo> queryPageList(EduKnowledgePointBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<EduKnowledgePoint> lqw = buildQueryWrapper(bo);
        Page<EduKnowledgePointVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<EduKnowledgePointVo> queryList(EduKnowledgePointBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<EduKnowledgePoint> buildQueryWrapper(EduKnowledgePointBo bo) {
        LambdaQueryWrapper<EduKnowledgePoint> lqw = Wrappers.lambdaQuery(EduKnowledgePoint.class);
        lqw.eq(bo.getCourseId() != null, EduKnowledgePoint::getCourseId, bo.getCourseId());
        lqw.like(StringUtils.isNotBlank(bo.getName()), EduKnowledgePoint::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), EduKnowledgePoint::getCategory, bo.getCategory());
        lqw.orderByAsc(EduKnowledgePoint::getSortOrder);
        return lqw;
    }

    @Override
    public EduKnowledgePointVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public Boolean insertByBo(EduKnowledgePointBo bo) {
        EduKnowledgePoint add = MapstructUtils.convert(bo, EduKnowledgePoint.class);
        return baseMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(EduKnowledgePointBo bo) {
        EduKnowledgePoint update = MapstructUtils.convert(bo, EduKnowledgePoint.class);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(List<Long> ids) {
        return baseMapper.deleteByIds(ids) > 0;
    }
}
