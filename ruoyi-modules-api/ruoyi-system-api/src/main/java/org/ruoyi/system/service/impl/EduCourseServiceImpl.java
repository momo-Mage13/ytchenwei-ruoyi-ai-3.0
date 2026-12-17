package org.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.deepseek.DeepSeekClient;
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
    private final DeepSeekClient deepSeekClient;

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
     * 生成AI大纲（DeepSeek真实生成，课程名称+简介任一即可）
     */
    @Override
    public String generateAiOutline(String courseName, String courseIntro) {
        if (StringUtils.isBlank(courseName) && StringUtils.isBlank(courseIntro)) {
            throw new ServiceException("课程名称与课程简介不能同时为空");
        }
        StringBuilder input = new StringBuilder();
        if (StringUtils.isNotBlank(courseName)) {
            input.append("课程名称：").append(courseName.trim()).append('\n');
        }
        if (StringUtils.isNotBlank(courseIntro)) {
            input.append("课程简介：").append(courseIntro.trim());
        }
        String system = "你是职业本科课程建设专家，擅长根据课程信息编制结构清晰的课程简介与教学大纲。";
        String user = "请根据以下课程信息，生成一份完整的课程简介与教学大纲（markdown格式），"
            + "包含课程定位、课程目标、各章节主题与要点、实践环节安排（不少于8个章节，覆盖基础到综合实践）：\n" + input;
        return deepSeekClient.chat(system, user);
    }

    /**
     * 异步生成AI大纲并保存到课程
     */
    @Async
    @Override
    public void generateAiOutlineAsync(String description, Long courseId) {
        try {
            String outline = generateAiOutline(null, description);
            EduCourse course = new EduCourse();
            course.setId(courseId);
            course.setAiOutline(outline);
            baseMapper.updateById(course);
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