package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 作业附件对象 edu_attachment（文件本体存本地磁盘，本表只存元数据）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_attachment")
public class EduAttachment extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 原始文件名 */
    private String originalName;

    /** 存储相对路径（yyyyMM/uuid.ext） */
    private String storedName;

    /** 文件大小（字节） */
    private Long fileSize;

    /** MIME类型 */
    private String contentType;

    /** 上传人用户ID */
    private Long uploadBy;
}
