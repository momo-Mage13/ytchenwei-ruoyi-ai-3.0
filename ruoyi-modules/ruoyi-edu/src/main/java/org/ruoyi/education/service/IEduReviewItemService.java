package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduReviewItemBo;
import org.ruoyi.education.domain.vo.EduReviewItemVo;

import java.util.List;
import java.util.Map;

/**
 * 学习复盘条目 Service 接口
 */
public interface IEduReviewItemService {

    /**
     * 分页查询复盘条目（学生仅可见本人数据）
     */
    TableDataInfo<EduReviewItemVo> queryPageList(EduReviewItemBo bo, PageQuery pageQuery);

    /**
     * 查询单条
     */
    EduReviewItemVo queryById(Long id);

    /**
     * 新增归档（学生手动归档）
     */
    Boolean insertByBo(EduReviewItemBo bo);

    /**
     * 修改解析/答案
     */
    Boolean updateByBo(EduReviewItemBo bo);

    /**
     * 标记已掌握
     */
    Boolean master(Long id);

    /**
     * 批量删除
     */
    Boolean deleteByIds(List<Long> ids);

    /**
     * 自动归档：答错或未通过时写入一条待补强记录（同题已有待补强记录则不重复）
     */
    void autoArchive(Long courseId, String sourceType, Long sourceId, Long knowledgePointId,
                     String wrongAnswer, String correctAnswer, String analysis);

    /**
     * 我的复盘统计（按知识点与来源分组）
     */
    Map<String, Object> myStats();
}
