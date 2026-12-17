package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduPaperBo;
import org.ruoyi.education.domain.vo.EduPaperVo;

import java.util.Map;

/**
 * 组卷与任务编排 Service 接口
 */
public interface IEduPaperService {

    /** 分页查询（教师端） */
    TableDataInfo<EduPaperVo> queryPageList(EduPaperBo bo, PageQuery pageQuery);

    /** 分页查询（学生端：在修课程已发布的） */
    TableDataInfo<EduPaperVo> myPage(Long courseId, PageQuery pageQuery);

    /** 详情（含题目） */
    Map<String, Object> detail(Long paperId);

    /** 新增（含题目关联） */
    Boolean insertByBo(EduPaperBo bo);

    /** 修改（含题目关联重建） */
    Boolean updateByBo(EduPaperBo bo);

    /** 删除 */
    Boolean deleteByIds(java.util.List<Long> ids);

    /** 发布：生成学生待办与通知 */
    Boolean publish(Long paperId);
}
