package org.ruoyi.education.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduLearningPath;
import org.ruoyi.education.domain.bo.EduLearningPathBo;
import org.ruoyi.education.domain.vo.EduLearningPathVo;
import org.ruoyi.education.mapper.EduLearningPathMapper;
import org.ruoyi.education.service.IEduLearningPathService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 学习路径Service业务层处理
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class EduLearningPathServiceImpl implements IEduLearningPathService {

    private final EduLearningPathMapper baseMapper;

    /**
     * 查询学习路径
     *
     * @param id 主键
     * @return 学习路径视图对象
     */
    @Override
    public EduLearningPathVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    /**
     * 分页查询学习路径列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 学习路径分页列表
     */
    @Override
    public TableDataInfo<EduLearningPathVo> queryPageList(EduLearningPathBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<EduLearningPath> lqw = buildQueryWrapper(bo);
        Page<EduLearningPathVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询学习路径列表
     *
     * @param bo 查询条件
     * @return 学习路径列表
     */
    @Override
    public List<EduLearningPathVo> queryList(EduLearningPathBo bo) {
        LambdaQueryWrapper<EduLearningPath> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    /**
     * 新增学习路径
     *
     * @param bo 学习路径业务对象
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(EduLearningPathBo bo) {
        EduLearningPath add = MapstructUtils.convert(bo, EduLearningPath.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改学习路径
     *
     * @param bo 学习路径业务对象
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(EduLearningPathBo bo) {
        EduLearningPath update = MapstructUtils.convert(bo, EduLearningPath.class);
        validEntityBeforeUpdate(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 校验并批量删除学习路径信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否成功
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
     * AI生成学习路径
     *
     * @param studentId 学生ID
     * @param courseId  课程ID
     * @return 学习路径数据(JSON格式)
     */
    @Override
    public String generateAiLearningPath(Long studentId, Long courseId) {
        log.info("开始为学生{}生成课程{}的AI学习路径", studentId, courseId);
        
        // TODO: 调用AI服务生成学习路径
        // 这里可以集成现有的chat模块AI服务
        // 示例返回JSON格式的学习路径数据
        
        String learningPathJson = String.format("""
            {
                "studentId": %d,
                "courseId": %d,
                "steps": [
                    {
                        "stepNumber": 1,
                        "title": "基础知识学习",
                        "description": "学习课程基础概念和理论",
                        "estimatedTime": "2小时",
                        "resources": ["视频1", "文档1"],
                        "assessment": "基础测试"
                    },
                    {
                        "stepNumber": 2,
                        "title": "实践练习",
                        "description": "通过实际练习巩固知识",
                        "estimatedTime": "3小时",
                        "resources": ["练习题集", "实验环境"],
                        "assessment": "实践作业"
                    },
                    {
                        "stepNumber": 3,
                        "title": "进阶学习",
                        "description": "深入学习高级主题",
                        "estimatedTime": "4小时",
                        "resources": ["高级教程", "案例研究"],
                        "assessment": "综合测试"
                    }
                ],
                "totalSteps": 3,
                "estimatedTotalTime": "9小时",
                "difficulty": "中等",
                "generatedBy": "AI",
                "generatedTime": "%s"
            }
            """, studentId, courseId, LocalDateTime.now().toString());
        
        log.info("AI学习路径生成完成");
        return learningPathJson;
    }

    /**
     * 构建查询条件
     *
     * @param bo 查询条件
     * @return LambdaQueryWrapper
     */
    private LambdaQueryWrapper<EduLearningPath> buildQueryWrapper(EduLearningPathBo bo) {
        LambdaQueryWrapper<EduLearningPath> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStudentId() != null, EduLearningPath::getStudentId, bo.getStudentId());
        lqw.eq(bo.getCourseId() != null, EduLearningPath::getCourseId, bo.getCourseId());
        lqw.like(StringUtils.isNotBlank(bo.getPathName()), EduLearningPath::getPathName, bo.getPathName());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), EduLearningPath::getStatus, bo.getStatus());
        lqw.eq(bo.getAiGenerated() != null, EduLearningPath::getAiGenerated, bo.getAiGenerated());
        lqw.orderByDesc(EduLearningPath::getCreateTime);
        return lqw;
    }

    /**
     * 保存前的数据校验
     *
     * @param entity 实体类
     */
    private void validEntityBeforeSave(EduLearningPath entity) {
        if (entity.getCurrentStep() == null) {
            entity.setCurrentStep(0);
        }
        if (entity.getTotalSteps() == null) {
            entity.setTotalSteps(0);
        }
        if (entity.getProgress() == null) {
            entity.setProgress(BigDecimal.ZERO);
        }
        if (entity.getAiGenerated() == null) {
            entity.setAiGenerated(1);
        }
        if (entity.getStatus() == null) {
            entity.setStatus("0");
        }
    }

    /**
     * 更新前的数据校验
     *
     * @param entity 实体类
     */
    private void validEntityBeforeUpdate(EduLearningPath entity) {
        // 可以在这里添加更新前的校验逻辑
    }
}
