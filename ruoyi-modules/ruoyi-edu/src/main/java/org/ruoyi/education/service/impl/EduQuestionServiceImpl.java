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
import org.ruoyi.education.domain.EduQuestion;
import org.ruoyi.education.domain.bo.EduQuestionBo;
import org.ruoyi.education.domain.vo.EduQuestionVo;
import org.ruoyi.education.mapper.EduQuestionMapper;
import org.ruoyi.education.service.IEduQuestionService;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class EduQuestionServiceImpl extends ServiceImpl<EduQuestionMapper, EduQuestion>
    implements IEduQuestionService {

    @Override
    public TableDataInfo<EduQuestionVo> queryPageList(EduQuestionBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<EduQuestion> lqw = buildQueryWrapper(bo);
        Page<EduQuestionVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    private LambdaQueryWrapper<EduQuestion> buildQueryWrapper(EduQuestionBo bo) {
        LambdaQueryWrapper<EduQuestion> lqw = Wrappers.lambdaQuery(EduQuestion.class);
        lqw.eq(bo.getCourseId() != null, EduQuestion::getCourseId, bo.getCourseId());
        lqw.eq(bo.getType() != null || bo.getQueryType() != null, EduQuestion::getType,
            bo.getType() != null ? bo.getType() : bo.getQueryType());
        lqw.like(StringUtils.isNotBlank(bo.getTitle()), EduQuestion::getTitle, bo.getTitle());
        lqw.eq(bo.getDifficulty() != null, EduQuestion::getDifficulty, bo.getDifficulty());
        lqw.eq(bo.getStatus() != null, EduQuestion::getStatus, bo.getStatus());
        lqw.apply(bo.getKnowledgePointId() != null,
            "FIND_IN_SET({0}, knowledge_points)", bo.getKnowledgePointId());
        lqw.orderByDesc(EduQuestion::getId);
        return lqw;
    }

    @Override
    public EduQuestionVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public Boolean insertByBo(EduQuestionBo bo) {
        EduQuestion add = MapstructUtils.convert(bo, EduQuestion.class);
        return baseMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(EduQuestionBo bo) {
        EduQuestion update = MapstructUtils.convert(bo, EduQuestion.class);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(List<Long> ids) {
        return baseMapper.deleteByIds(ids) > 0;
    }
}
