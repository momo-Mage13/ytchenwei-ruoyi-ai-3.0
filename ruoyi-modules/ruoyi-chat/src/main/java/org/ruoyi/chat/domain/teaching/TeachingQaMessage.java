package org.ruoyi.chat.domain.teaching;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 教学问答消息
 */
@Data
@TableName("teaching_qa_message")
public class TeachingQaMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    /**
     * user/assistant/system
     */
    private String role;

    private String content;

    /**
     * 引用片段JSON数组字符串
     */
    private String referencesJson;

    private Date createTime;
}
