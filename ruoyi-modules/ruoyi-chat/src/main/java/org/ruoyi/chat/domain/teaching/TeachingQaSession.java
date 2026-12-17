package org.ruoyi.chat.domain.teaching;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 教学问答会话
 */
@Data
@TableName("teaching_qa_session")
public class TeachingQaSession implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long knowledgeId;

    private String title;

    private Date createTime;

    private Date updateTime;
}
