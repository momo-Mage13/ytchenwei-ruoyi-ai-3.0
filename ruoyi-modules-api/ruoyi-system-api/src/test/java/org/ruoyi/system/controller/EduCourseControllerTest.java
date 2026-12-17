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
import org.ruoyi.system.domain.bo.EduCourseBo;
import org.ruoyi.system.domain.vo.EduCourseVo;
import org.ruoyi.system.service.IEduCourseService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 课程管理Controller测试
 *
 * @author 田逸飞
 * @date 2026-05-07
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("课程管理Controller测试")
public class EduCourseControllerTest {

    @Mock
    private IEduCourseService eduCourseService;

    @InjectMocks
    private EduCourseController eduCourseController;

    private EduCourseBo testCourse;

    @BeforeEach
    void setUp() {
        testCourse = new EduCourseBo();
        testCourse.setCourseName("Java编程基础");
        testCourse.setCourseCode("JAVA_TEST_001");
        testCourse.setCourseIntro("Java入门课程测试");
        testCourse.setCourseCategory("编程语言");
        testCourse.setDifficulty(1);
        testCourse.setTeacher("测试老师");
        testCourse.setCourseHour(48);
    }

    @Test
    @DisplayName("测试查询课程列表")
    void testListCourses() {
        // 准备测试数据
        List<EduCourseVo> courseList = new ArrayList<>();
        EduCourseVo vo = new EduCourseVo();
        vo.setId(1L);
        vo.setCourseName("Java编程基础");
        courseList.add(vo);

        TableDataInfo<EduCourseVo> tableData = new TableDataInfo<>();
        tableData.setRows(courseList);
        tableData.setTotal(1L);

        when(eduCourseService.queryPageList(any(EduCourseBo.class), any(PageQuery.class)))
            .thenReturn(tableData);

        // 执行测试
        TableDataInfo<EduCourseVo> result = eduCourseController.list(testCourse, new PageQuery());

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getTotal());
        assertEquals(1, result.getRows().size());
        assertEquals("Java编程基础", result.getRows().get(0).getCourseName());
    }

    @Test
    @DisplayName("测试获取课程详情")
    void testGetInfo() {
        // 准备测试数据
        EduCourseVo vo = new EduCourseVo();
        vo.setId(1L);
        vo.setCourseName("Java编程基础");
        vo.setCourseCode("JAVA001");

        when(eduCourseService.queryById(1L)).thenReturn(vo);

        // 执行测试
        R<EduCourseVo> result = eduCourseController.getInfo(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals("Java编程基础", result.getData().getCourseName());
    }

    @Test
    @DisplayName("测试新增课程")
    void testAdd() {
        // 模拟Service返回成功
        when(eduCourseService.insertByBo(any(EduCourseBo.class))).thenReturn(true);

        // 执行测试
        R<Void> result = eduCourseController.add(testCourse);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(eduCourseService, times(1)).insertByBo(testCourse);
    }

    @Test
    @DisplayName("测试修改课程")
    void testEdit() {
        // 设置ID
        testCourse.setId(1L);

        // 模拟Service返回成功
        when(eduCourseService.updateByBo(any(EduCourseBo.class))).thenReturn(true);

        // 执行测试
        R<Void> result = eduCourseController.edit(testCourse);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(eduCourseService, times(1)).updateByBo(testCourse);
    }

    @Test
    @DisplayName("测试删除课程")
    void testRemove() {
        // 模拟Service返回成功
        when(eduCourseService.deleteWithValidByIds(anyList(), anyBoolean())).thenReturn(true);

        // 执行测试
        Long[] ids = {1L, 2L, 3L};
        R<Void> result = eduCourseController.remove(ids);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(eduCourseService, times(1)).deleteWithValidByIds(Arrays.asList(ids), true);
    }

    @Test
    @DisplayName("测试生成AI大纲")
    void testGenerateOutline() {
        // 模拟Service返回大纲
        String outline = "第一章：Java概述\n第二章：环境搭建";
        when(eduCourseService.generateAiOutline(anyString(), anyString())).thenReturn(outline);

        // 执行测试
        R<String> result = eduCourseController.generateOutline(testCourse);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(outline, result.getData());
    }
}
