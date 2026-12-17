package org.ruoyi.education.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduAiSuggestion;
import org.ruoyi.education.domain.vo.EduAiSuggestionVo;

/**
 * AI 建议记录 Mapper 接口
 */
@Mapper
public interface EduAiSuggestionMapper extends BaseMapperPlus<EduAiSuggestion, EduAiSuggestionVo> {
}
