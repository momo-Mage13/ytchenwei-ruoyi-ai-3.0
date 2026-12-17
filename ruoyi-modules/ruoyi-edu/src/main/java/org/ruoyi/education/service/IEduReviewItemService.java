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
     * 我的复盘统计（按知识点与来源分组）
     */
    Map<String, Object> myStats();
}
