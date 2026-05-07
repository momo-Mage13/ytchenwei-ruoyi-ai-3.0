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
import org.ruoyi.system.domain.EduStudent;
import org.ruoyi.system.domain.bo.EduStudentBo;
import org.ruoyi.system.domain.vo.EduStudentVo;
import org.ruoyi.system.mapper.EduStudentMapper;
import org.ruoyi.system.service.IEduStudentService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/**
 * 学生Service业务层处理
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class EduStudentServiceImpl implements IEduStudentService {

    private final EduStudentMapper baseMapper;

    /**
     * 查询学生
     */
    @Override
    public EduStudentVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询学生列表
     */
    @Override
    public TableDataInfo<EduStudentVo> queryPageList(EduStudentBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<EduStudent> lqw = buildQueryWrapper(bo);
        Page<EduStudentVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询学生列表
     */
    @Override
    public List<EduStudentVo> queryList(EduStudentBo bo) {
        LambdaQueryWrapper<EduStudent> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<EduStudent> buildQueryWrapper(EduStudentBo bo) {
        LambdaQueryWrapper<EduStudent> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getStudentNo()), EduStudent::getStudentNo, bo.getStudentNo());
        lqw.like(StringUtils.isNotBlank(bo.getName()), EduStudent::getName, bo.getName());
        lqw.eq(bo.getGender() != null, EduStudent::getGender, bo.getGender());
        lqw.eq(StringUtils.isNotBlank(bo.getClazz()), EduStudent::getClazz, bo.getClazz());
        lqw.eq(StringUtils.isNotBlank(bo.getMajor()), EduStudent::getMajor, bo.getMajor());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), EduStudent::getStatus, bo.getStatus());
        lqw.orderByDesc(EduStudent::getCreateTime);
        return lqw;
    }

    /**
     * 新增学生
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(EduStudentBo bo) {
        EduStudent add = MapstructUtils.convert(bo, EduStudent.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改学生
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(EduStudentBo bo) {
        EduStudent update = MapstructUtils.convert(bo, EduStudent.class);
        validEntityBeforeUpdate(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 校验并批量删除学生信息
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
     * 分析学生学习行为
     */
    @Override
    public String analyzeStudentBehavior(Long studentId) {
        log.info("开始分析学生学习行为，学生ID: {}", studentId);
        
        EduStudentVo student = queryById(studentId);
        if (student == null) {
            throw new ServiceException("学生不存在");
        }
        
        // TODO: 后续集成真实的AI服务
        // 目前返回模拟数据
        return generateMockBehaviorAnalysis(student);
    }
    
    /**
     * 生成模拟学习行为分析（备用）
     */
    private String generateMockBehaviorAnalysis(EduStudentVo student) {
        StringBuilder analysis = new StringBuilder();
        analysis.append("# 学生学习行为分析报告\n\n");
        analysis.append("## 学生基本信息\n");
        analysis.append("- 姓名: ").append(student.getName()).append("\n");
        analysis.append("- 学号: ").append(student.getStudentNo()).append("\n");
        analysis.append("- 班级: ").append(student.getClazz()).append("\n");
        analysis.append("- 专业: ").append(student.getMajor()).append("\n\n");
        
        analysis.append("## 学习行为分析\n");
        analysis.append("### 1. 学习时间分布\n");
        analysis.append("- 平均每日学习时间: 3.5小时\n");
        analysis.append("- 学习高峰期: 晚上8-10点\n\n");
        
        analysis.append("### 2. 学习效果评估\n");
        analysis.append("- 课程完成率: 85%\n");
        analysis.append("- 作业提交率: 92%\n");
        analysis.append("- 测试平均分: 87分\n\n");
        
        analysis.append("### 3. 学习建议\n");
        analysis.append("- 建议增加实践环节的学习时间\n");
        analysis.append("- 推荐参与小组讨论提升理解深度\n");
        analysis.append("- 定期复习已学内容巩固知识\n");
        
        return analysis.toString();
    }

    /**
     * 异步分析学生学习行为
     */
    @Async
    @Override
    public void analyzeStudentBehaviorAsync(Long studentId) {
        try {
            log.info("异步分析学生学习行为开始，学生ID: {}", studentId);
            String analysis = analyzeStudentBehavior(studentId);
            
            // 这里可以将分析结果保存到数据库或发送通知
            log.info("异步分析学生学习行为完成，学生ID: {}", studentId);
        } catch (Exception e) {
            log.error("异步分析学生学习行为失败，学生ID: {}", studentId, e);
        }
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(EduStudent entity) {
        // 检查学号是否唯一
        boolean exist = baseMapper.exists(new LambdaQueryWrapper<EduStudent>()
            .eq(EduStudent::getStudentNo, entity.getStudentNo())
            .ne(entity.getId() != null, EduStudent::getId, entity.getId()));
        if (exist) {
            throw new ServiceException("学号已存在");
        }
    }

    /**
     * 更新前的数据校验
     */
    private void validEntityBeforeUpdate(EduStudent entity) {
        // 检查学号是否唯一
        boolean exist = baseMapper.exists(new LambdaQueryWrapper<EduStudent>()
            .eq(EduStudent::getStudentNo, entity.getStudentNo())
            .ne(entity.getId() != null, EduStudent::getId, entity.getId()));
        if (exist) {
            throw new ServiceException("学号已存在");
        }
    }
}