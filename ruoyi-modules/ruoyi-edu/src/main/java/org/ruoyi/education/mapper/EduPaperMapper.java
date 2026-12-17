package org.ruoyi.education.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduPaper;
import org.ruoyi.education.domain.vo.EduPaperVo;

/**
 * 组卷与任务模板 Mapper 接口
 */
@Mapper
public interface EduPaperMapper extends BaseMapperPlus<EduPaper, EduPaperVo> {
}
