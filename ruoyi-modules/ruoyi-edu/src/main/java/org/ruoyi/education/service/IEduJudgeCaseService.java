package org.ruoyi.education.service;

import org.ruoyi.education.domain.bo.EduJudgeCaseBo;
import org.ruoyi.education.domain.vo.EduJudgeCaseVo;

import java.util.List;

/**
 * 统一测试用例服务（2作业 3练习 4实训关卡；仅教师端，期望输出严禁下发学生端）
 */
public interface IEduJudgeCaseService {

    List<EduJudgeCaseVo> queryList(EduJudgeCaseBo bo);

    EduJudgeCaseVo queryById(Long id);

    Boolean insertByBo(EduJudgeCaseBo bo);

    Boolean updateByBo(EduJudgeCaseBo bo);

    Boolean deleteByIds(List<Long> ids);
}
