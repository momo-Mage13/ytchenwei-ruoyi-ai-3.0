package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.education.domain.EduJudgeCase;
import org.ruoyi.education.domain.bo.EduJudgeCaseBo;
import org.ruoyi.education.domain.vo.EduJudgeCaseVo;
import org.ruoyi.education.mapper.EduJudgeCaseMapper;
import org.ruoyi.education.service.IEduJudgeCaseService;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class EduJudgeCaseServiceImpl extends ServiceImpl<EduJudgeCaseMapper, EduJudgeCase>
    implements IEduJudgeCaseService {

    @Override
    public List<EduJudgeCaseVo> queryList(EduJudgeCaseBo bo) {
        if (bo.getBizType() == null || bo.getBizId() == null) {
            throw new ServiceException("请指定用例所属的业务类型与业务ID");
        }
        LambdaQueryWrapper<EduJudgeCase> lqw = Wrappers.lambdaQuery(EduJudgeCase.class)
            .eq(EduJudgeCase::getBizType, bo.getBizType())
            .eq(EduJudgeCase::getBizId, bo.getBizId())
            .orderByAsc(EduJudgeCase::getSortOrder);
        return baseMapper.selectVoList(lqw);
    }

    @Override
    public EduJudgeCaseVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public Boolean insertByBo(EduJudgeCaseBo bo) {
        EduJudgeCase add = MapstructUtils.convert(bo, EduJudgeCase.class);
        return baseMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(EduJudgeCaseBo bo) {
        EduJudgeCase update = MapstructUtils.convert(bo, EduJudgeCase.class);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteByIds(List<Long> ids) {
        return baseMapper.deleteByIds(ids) > 0;
    }
}
