package org.ruoyi.system.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.system.domain.bo.EduCourseBo;
import org.ruoyi.system.domain.vo.EduCourseVo;

import java.util.Collection;
import java.util.List;

/**
 * 课程Service接口
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
public interface IEduCourseService {

    /**
     * 查询课程
     */
    EduCourseVo queryById(Long id);

    /**
     * 查询课程列表
     */
    TableDataInfo<EduCourseVo> queryPageList(EduCourseBo bo, PageQuery pageQuery);

    /**
     * 查询课程列表
     */
    List<EduCourseVo> queryList(EduCourseBo bo);

    /**
     * 新增课程
     */
    Boolean insertByBo(EduCourseBo bo);

    /**
     * 修改课程
     */
    Boolean updateByBo(EduCourseBo bo);

    /**
     * 校验并批量删除课程信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 生成AI大纲（课程名称+简介任一即可）
     */
    String generateAiOutline(String courseName, String courseIntro);

    /**
     * 异步生成AI大纲
     */
    void generateAiOutlineAsync(String description, Long courseId);
}