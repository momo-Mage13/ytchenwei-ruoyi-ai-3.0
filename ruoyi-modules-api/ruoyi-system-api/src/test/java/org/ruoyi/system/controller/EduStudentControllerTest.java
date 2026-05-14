package org.ruoyi.system.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.system.domain.bo.EduStudentBo;
import org.ruoyi.system.domain.vo.EduStudentVo;
import org.ruoyi.system.service.IEduStudentService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 学生管理Controller测试
 *
 * @author 田逸飞
 * @date 2026-05-07
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("学生管理Controller测试")
public class EduStudentControllerTest {

    @Mock
    private IEduStudentService eduStudentService;

    @InjectMocks
    private EduStudentController eduStudentController;

    private EduStudentBo testStudent;

    @BeforeEach
    void setUp() {
        testStudent = new EduStudentBo();
        testStudent.setStudentNo("2024TEST001");
        testStudent.setName("测试学生");
        testStudent.setGender(1);
        testStudent.setAge(20);
        testStudent.setPhone("13800138000");
        testStudent.setEmail("test@example.com");
        testStudent.setClazz("测试班级");
        testStudent.setMajor("计算机科学与技术");
    }

    @Test
    @DisplayName("测试查询学生列表")
    void testListStudents() {
        // 准备测试数据
        List<EduStudentVo> studentList = new ArrayList<>();
        EduStudentVo vo = new EduStudentVo();
        vo.setId(1L);
        vo.setStudentNo("2024001");
        vo.setName("张三");
        studentList.add(vo);

        TableDataInfo<EduStudentVo> tableData = new TableDataInfo<>();
        tableData.setRows(studentList);
        tableData.setTotal(1L);

        when(eduStudentService.queryPageList(any(EduStudentBo.class), any(PageQuery.class)))
            .thenReturn(tableData);

        // 执行测试
        TableDataInfo<EduStudentVo> result = eduStudentController.list(testStudent, new PageQuery());

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getTotal());
        assertEquals(1, result.getRows().size());
        assertEquals("张三", result.getRows().get(0).getName());
    }

    @Test
    @DisplayName("测试获取学生详情")
    void testGetInfo() {
        // 准备测试数据
        EduStudentVo vo = new EduStudentVo();
        vo.setId(1L);
        vo.setStudentNo("2024001");
        vo.setName("张三");

        when(eduStudentService.queryById(1L)).thenReturn(vo);

        // 执行测试
        R<EduStudentVo> result = eduStudentController.getInfo(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals("张三", result.getData().getName());
    }

    @Test
    @DisplayName("测试新增学生")
    void testAdd() {
        // 模拟Service返回成功
        when(eduStudentService.insertByBo(any(EduStudentBo.class))).thenReturn(true);

        // 执行测试
        R<Void> result = eduStudentController.add(testStudent);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(eduStudentService, times(1)).insertByBo(testStudent);
    }

    @Test
    @DisplayName("测试修改学生")
    void testEdit() {
        // 设置ID
        testStudent.setId(1L);

        // 模拟Service返回成功
        when(eduStudentService.updateByBo(any(EduStudentBo.class))).thenReturn(true);

        // 执行测试
        R<Void> result = eduStudentController.edit(testStudent);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(eduStudentService, times(1)).updateByBo(testStudent);
    }

    @Test
    @DisplayName("测试删除学生")
    void testRemove() {
        // 模拟Service返回成功
        when(eduStudentService.deleteWithValidByIds(anyList(), anyBoolean())).thenReturn(true);

        // 执行测试
        Long[] ids = {1L, 2L, 3L};
        R<Void> result = eduStudentController.remove(ids);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(eduStudentService, times(1)).deleteWithValidByIds(Arrays.asList(ids), true);
    }

    @Test
    @DisplayName("测试分析学生学习行为")
    void testAnalyzeStudentBehavior() {
        // 模拟Service返回分析结果
        String analysis = "该学生学习态度积极，表现优秀";
        
        // 使用 doReturn 而不是 when，避免某些情况下的问题
        doReturn(analysis).when(eduStudentService).analyzeStudentBehavior(anyLong());

        // 执行测试
        R<String> result = eduStudentController.analyzeStudentBehavior(1L);

        // 调试输出
        System.out.println("========== 测试调试信息 ==========");
        System.out.println("Result object: " + result);
        System.out.println("Result is null: " + (result == null));
        if (result != null) {
            System.out.println("Result Code: " + result.getCode());
            System.out.println("Result Msg: " + result.getMsg());
            System.out.println("Result Data: " + result.getData());
            System.out.println("Result Data is null: " + (result.getData() == null));
        }
        System.out.println("Expected analysis: " + analysis);
        System.out.println("====================================");

        // 验证结果
        assertNotNull(result, "返回结果不应为null");
        assertEquals(200, result.getCode(), "返回码应为200");
        assertNotNull(result.getData(), "分析结果不应为null");
        assertEquals(analysis, result.getData(), "分析结果应与预期一致");
        
        // 验证Service方法被调用
        verify(eduStudentService, times(1)).analyzeStudentBehavior(1L);
    }
}
