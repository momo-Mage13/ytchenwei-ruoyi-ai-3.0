package org.ruoyi.education.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.ruoyi.core.mapper.BaseMapperPlus;
import org.ruoyi.education.domain.EduNotification;
import org.ruoyi.education.domain.vo.EduNotificationVo;

/**
 * 通知消息 Mapper 接口
 */
@Mapper
public interface EduNotificationMapper extends BaseMapperPlus<EduNotification, EduNotificationVo> {
}
