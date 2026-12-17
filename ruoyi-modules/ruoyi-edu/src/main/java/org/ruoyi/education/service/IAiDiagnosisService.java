package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduDiagnosisSubmitBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;

/**
 * AI代码诊断服务（biz_type=1，结果进学习档案）
 */
public interface IAiDiagnosisService {

    /**
     * 提交代码进行AI诊断
     */
    EduCodeSubmissionVo submit(EduDiagnosisSubmitBo bo);

    /**
     * 我的诊断记录（分页）
     */
    TableDataInfo<EduCodeSubmissionVo> myRecords(PageQuery pageQuery);

    /**
     * 我的诊断详情（校验归属）
     */
    EduCodeSubmissionVo myDetail(Long id);
}
