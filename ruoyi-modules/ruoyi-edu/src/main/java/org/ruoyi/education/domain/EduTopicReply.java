package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 议题回复对象 edu_topic_reply
 */
@Data
@TableName("edu_topic_reply")
public class EduTopicReply implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 议题ID */
    private Long topicId;

    /** 回复人ID（AI为0） */
    private Long replierId;

    /** 回复人角色 student/teacher/ai */
    private String replierRole;

    /** 回复内容 */
    private String content;

    /** 是否被采纳 */
    private Integer isAdopted;

    /** 创建时间 */
    private Date createTime;
}
