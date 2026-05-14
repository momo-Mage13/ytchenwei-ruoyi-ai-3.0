package org.ruoyi.system.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.system.domain.bo.EduStudentBo;
import org.ruoyi.system.domain.vo.EduStudentVo;

import java.util.Collection;
import java.util.List;

/**
 * 学生Service接口
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
public interface IEduStudentService {

    /**
     * 查询学生
     */
    EduStudentVo queryById(Long id);

    /**
     * 查询学生列表
     */
    TableDataInfo<EduStudentVo> queryPageList(EduStudentBo bo, PageQuery pageQuery);

    /**
     * 查询学生列表
     */
    List<EduStudentVo> queryList(EduStudentBo bo);

    /**
     * 新增学生
     */
    Boolean insertByBo(EduStudentBo bo);

    /**
     * 修改学生
     */
    Boolean updateByBo(EduStudentBo bo);

    /**
     * 校验并批量删除学生信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 分析学生学习行为
     */
    String analyzeStudentBehavior(Long studentId);

    /**
     * 异步分析学生学习行为
     */
    void analyzeStudentBehaviorAsync(Long studentId);
}