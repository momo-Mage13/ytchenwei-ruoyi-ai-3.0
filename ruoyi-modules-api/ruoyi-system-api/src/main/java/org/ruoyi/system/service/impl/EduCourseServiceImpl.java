package org.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.system.domain.EduCourse;
import org.ruoyi.system.domain.bo.EduCourseBo;
import org.ruoyi.system.domain.vo.EduCourseVo;
import org.ruoyi.system.mapper.EduCourseMapper;
import org.ruoyi.system.service.IEduCourseService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * 课程Service业务层处理
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class EduCourseServiceImpl implements IEduCourseService {

    private final EduCourseMapper baseMapper;

    /**
     * 查询课程
     */
    @Override
    public EduCourseVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询课程列表
     */
    @Override
    public TableDataInfo<EduCourseVo> queryPageList(EduCourseBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<EduCourse> lqw = buildQueryWrapper(bo);
        Page<EduCourseVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询课程列表
     */
    @Override
    public List<EduCourseVo> queryList(EduCourseBo bo) {
        LambdaQueryWrapper<EduCourse> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<EduCourse> buildQueryWrapper(EduCourseBo bo) {
        LambdaQueryWrapper<EduCourse> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getCourseName()), EduCourse::getCourseName, bo.getCourseName());
        lqw.eq(StringUtils.isNotBlank(bo.getCourseCode()), EduCourse::getCourseCode, bo.getCourseCode());
        lqw.eq(StringUtils.isNotBlank(bo.getCourseCategory()), EduCourse::getCourseCategory, bo.getCourseCategory());
        lqw.eq(bo.getDifficulty() != null, EduCourse::getDifficulty, bo.getDifficulty());
        lqw.eq(StringUtils.isNotBlank(bo.getTeacher()), EduCourse::getTeacher, bo.getTeacher());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), EduCourse::getStatus, bo.getStatus());
        lqw.orderByDesc(EduCourse::getCreateTime);
        return lqw;
    }

    /**
     * 新增课程
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(EduCourseBo bo) {
        EduCourse add = MapstructUtils.convert(bo, EduCourse.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
            // 异步生成AI大纲
            if (StringUtils.isNotBlank(bo.getCourseIntro())) {
                generateAiOutlineAsync(bo.getCourseIntro(), add.getId());
            }
        }
        return flag;
    }

    /**
     * 修改课程
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(EduCourseBo bo) {
        EduCourse update = MapstructUtils.convert(bo, EduCourse.class);
        validEntityBeforeUpdate(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 校验并批量删除课程信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 生成AI大纲
     */
    @Override
    public String generateAiOutline(String description) {
        log.info("开始生成AI大纲，描述: {}", description);
        
        // TODO: 后续集成真实的AI服务
        // 目前返回模拟数据
        return generateMockOutline(description);
    }
    
    /**
     * 生成模拟大纲（备用）
     */
    private String generateMockOutline(String description) {
        StringBuilder outline = new StringBuilder();
        outline.append("# 课程大纲\n\n");
        outline.append("## 第一章 课程介绍\n");
        outline.append("- 1.1 课程概述\n");
        outline.append("- 1.2 学习目标\n\n");
        outline.append("## 第二章 基础知识\n");
        outline.append("- 2.1 基本概念\n");
        outline.append("- 2.2 核心原理\n\n");
        outline.append("## 第三章 实践应用\n");
        outline.append("- 3.1 案例分析\n");
        outline.append("- 3.2 项目实战\n\n");
        outline.append("## 第四章 总结与展望\n");
        outline.append("- 4.1 课程总结\n");
        outline.append("- 4.2 未来发展方向\n");
        return outline.toString();
    }

    /**
     * 异步生成AI大纲
     */
    @Async
    @Override
    public void generateAiOutlineAsync(String description, Long courseId) {
        try {
            log.info("异步生成AI大纲开始，课程ID: {}", courseId);
            String outline = generateAiOutline(description);
            
            // 更新课程的AI大纲
            EduCourse course = new EduCourse();
            course.setId(courseId);
            // 将大纲保存到数据库（需要根据实际表结构调整）
            // 如果edu_course表有ai_outline字段，可以这样保存：
            // course.setAiOutline(outline);
            // baseMapper.updateById(course);
            
            log.info("异步生成AI大纲完成，课程ID: {}, 大纲长度: {}", courseId, outline.length());
        } catch (Exception e) {
            log.error("异步生成AI大纲失败，课程ID: {}", courseId, e);
        }
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(EduCourse entity) {
        // 检查课程编号是否唯一
        boolean exist = baseMapper.exists(new LambdaQueryWrapper<EduCourse>()
            .eq(EduCourse::getCourseCode, entity.getCourseCode())
            .ne(entity.getId() != null, EduCourse::getId, entity.getId()));
        if (exist) {
            throw new ServiceException("课程编号已存在");
        }
    }

    /**
     * 更新前的数据校验
     */
    private void validEntityBeforeUpdate(EduCourse entity) {
        // 检查课程编号是否唯一
        boolean exist = baseMapper.exists(new LambdaQueryWrapper<EduCourse>()
            .eq(EduCourse::getCourseCode, entity.getCourseCode())
            .ne(entity.getId() != null, EduCourse::getId, entity.getId()));
        if (exist) {
            throw new ServiceException("课程编号已存在");
        }
    }
}