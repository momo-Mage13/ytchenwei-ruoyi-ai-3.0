package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduCodeSubmitBo;
import org.ruoyi.education.domain.bo.EduReviewBo;
import org.ruoyi.education.domain.bo.EduTrainingBo;
import org.ruoyi.education.domain.bo.EduTrainingStageBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.domain.vo.EduTrainingStageVo;
import org.ruoyi.education.domain.vo.EduTrainingVo;

import java.util.List;
import java.util.Map;

/**
 * 实训项目服务：任务书/指导书/闯关关卡/在线编译判分/复核，全过程进学习档案
 */
public interface IEduTrainingService {

    TableDataInfo<EduTrainingVo> queryPageList(EduTrainingBo bo, PageQuery pageQuery);

    EduTrainingVo queryById(Long id);

    Boolean insertByBo(EduTrainingBo bo);

    Boolean updateByBo(EduTrainingBo bo);

    Boolean deleteWithValidByIds(List<Long> ids);

    Boolean publish(Long id);

    // ---- 关卡管理（教师） ----

    List<EduTrainingStageVo> stageList(Long trainingId);

    Boolean stageInsert(EduTrainingStageBo bo);

    Boolean stageUpdate(EduTrainingStageBo bo);

    Boolean stageDelete(List<Long> ids);

    // ---- 提交与复核（教师） ----

    TableDataInfo<EduCodeSubmissionVo> submissions(Long trainingId, Long stageId, PageQuery pageQuery);

    Boolean review(EduReviewBo bo);

    // ---- 学生端 ----

    /** 我的实训列表（含进度） */
    List<Map<String, Object>> myList(Long courseId);

    /** 实训工作台数据：任务书+指导书+关卡+我的状态（不含用例期望输出） */
    Map<String, Object> workbench(Long trainingId);

    /** 自定义输入运行（不计分） */
    Map<String, Object> run(Long stageId, String code, String stdin);

    /** 提交关卡代码（统一判分管线，通关判定） */
    EduCodeSubmissionVo submit(EduCodeSubmitBo bo);

    /** 关卡我的提交历史 */
    List<EduCodeSubmissionVo> myStageSubmissions(Long stageId);
}
