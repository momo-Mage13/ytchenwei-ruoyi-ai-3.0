package org.ruoyi.system.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ruoyi.system.domain.vo.EduStudentVo;
import org.ruoyi.system.mapper.EduStudentMapper;
import org.ruoyi.system.service.impl.EduStudentServiceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * 学生Service业务层测试
 *
 * @author 田逸飞
 * @date 2026-05-07
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("学生Service业务层测试")
public class EduStudentServiceTest {

    @Mock
    private EduStudentMapper eduStudentMapper;

    private IEduStudentService eduStudentService;

    @BeforeEach
    void setUp() {
        // 手动创建 Service 实例并注入 mock 的 Mapper
        eduStudentService = new EduStudentServiceImpl(eduStudentMapper);
    }

    @Test
    @DisplayName("测试分析学生学习行为 - Service层")
    void testAnalyzeStudentBehavior() {
        // 准备测试数据
        EduStudentVo student = new EduStudentVo();
        student.setId(1L);
        student.setStudentNo("2024001");
        student.setName("张三");
        student.setClazz("计算机1班");
        student.setMajor("计算机科学与技术");

        // 模拟 Mapper 返回学生信息
        when(eduStudentMapper.selectVoById(1L)).thenReturn(student);

        // 执行测试
        String result = eduStudentService.analyzeStudentBehavior(1L);

        // 验证结果
        assertNotNull(result, "分析结果不应为null");
        assertTrue(result.contains("张三"), "分析结果应包含学生姓名");
        assertTrue(result.contains("学习行为分析"), "分析结果应包含分析标题");
        
        // 验证 Mapper 被调用
        verify(eduStudentMapper, times(1)).selectVoById(1L);
        
        System.out.println("分析结果: " + result);
    }
}
