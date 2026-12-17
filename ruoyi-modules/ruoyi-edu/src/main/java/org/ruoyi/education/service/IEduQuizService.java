package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduQuizBo;
import org.ruoyi.education.domain.bo.EduQuizSubmitBo;
import org.ruoyi.education.domain.vo.EduQuizVo;

import java.util.List;
import java.util.Map;

/**
 * 随堂测验 Service 接口
 */
public interface IEduQuizService {

    /** 教师端分页查询 */
    TableDataInfo<EduQuizVo> queryPageList(EduQuizBo bo, PageQuery pageQuery);

    /** 学生端：我在修课程的已发布测验（含是否已作答） */
    TableDataInfo<EduQuizVo> myPage(Long courseId, PageQuery pageQuery);

    /** 测验详情（含题目，学生端不含答案） */
    Map<String, Object> detail(Long quizId);

    /** 新增测验（含题目） */
    Boolean insertByBo(EduQuizBo bo);

    /** 修改测验（含题目） */
    Boolean updateByBo(EduQuizBo bo);

    /** 删除测验 */
    Boolean deleteByIds(List<Long> ids);

    /** 发布测验 */
    Boolean publish(Long quizId);

    /** 结束测验 */
    Boolean finish(Long quizId);

    /** 学生作答（自动判分） */
    Map<String, Object> submit(EduQuizSubmitBo bo);

    /** 测验统计：参与人数、平均分、每题正确率 */
    Map<String, Object> stats(Long quizId);
}
