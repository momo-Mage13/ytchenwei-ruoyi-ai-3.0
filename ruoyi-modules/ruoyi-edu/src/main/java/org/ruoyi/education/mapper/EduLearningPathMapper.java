package org.ruoyi.education.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduLearningPath;
import org.ruoyi.education.domain.vo.EduLearningPathVo;

import java.util.List;

/**
 * 学习路径Mapper接口
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Mapper
public interface EduLearningPathMapper extends BaseMapperPlus<EduLearningPath, EduLearningPathVo> {

    /**
     * 查询学习路径列表
     *
     * @param vo 学习路径视图对象
     * @return 学习路径集合
     */
    List<EduLearningPathVo> selectLearningPathList(EduLearningPathVo vo);
}
