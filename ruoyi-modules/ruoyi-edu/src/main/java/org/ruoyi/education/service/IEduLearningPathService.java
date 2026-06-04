package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduLearningPath;
import org.ruoyi.education.domain.bo.EduLearningPathBo;
import org.ruoyi.education.domain.vo.EduLearningPathVo;

import java.util.Collection;
import java.util.List;

/**
 * 学习路径Service接口
 *
 * @author ruoyi
 * @date 2025-05-07
 */
public interface IEduLearningPathService {

    /**
     * 查询学习路径
     *
     * @param id 主键
     * @return 学习路径视图对象
     */
    EduLearningPathVo queryById(Long id);

    /**
     * 分页查询学习路径列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 学习路径分页列表
     */
    TableDataInfo<EduLearningPathVo> queryPageList(EduLearningPathBo bo, PageQuery pageQuery);

    /**
     * 查询学习路径列表
     *
     * @param bo 查询条件
     * @return 学习路径列表
     */
    List<EduLearningPathVo> queryList(EduLearningPathBo bo);

    /**
     * 新增学习路径
     *
     * @param bo 学习路径业务对象
     * @return 是否成功
     */
    Boolean insertByBo(EduLearningPathBo bo);

    /**
     * 修改学习路径
     *
     * @param bo 学习路径业务对象
     * @return 是否成功
     */
    Boolean updateByBo(EduLearningPathBo bo);

    /**
     * 校验并批量删除学习路径信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * AI生成学习路径
     *
     * @param studentId 学生ID
     * @param courseId  课程ID
     * @return 学习路径数据(JSON格式)
     */
    String generateAiLearningPath(Long studentId, Long courseId);
}
