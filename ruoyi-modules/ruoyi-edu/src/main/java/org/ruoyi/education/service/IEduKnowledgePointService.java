package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduKnowledgePointBo;
import org.ruoyi.education.domain.vo.EduKnowledgePointVo;

import java.util.List;

/**
 * 课程知识点服务（练习/实训/诊断/学情聚合纽带）
 */
public interface IEduKnowledgePointService {

    TableDataInfo<EduKnowledgePointVo> queryPageList(EduKnowledgePointBo bo, PageQuery pageQuery);

    List<EduKnowledgePointVo> queryList(EduKnowledgePointBo bo);

    EduKnowledgePointVo queryById(Long id);

    Boolean insertByBo(EduKnowledgePointBo bo);

    Boolean updateByBo(EduKnowledgePointBo bo);

    Boolean deleteWithValidByIds(List<Long> ids);
}
