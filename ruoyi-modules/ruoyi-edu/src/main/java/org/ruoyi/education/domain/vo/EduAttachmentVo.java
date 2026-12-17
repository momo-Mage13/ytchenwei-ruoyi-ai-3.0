package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduAttachment;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 附件视图对象
 */
@Data
@AutoMapper(target = EduAttachment.class)
public class EduAttachmentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String originalName;

    private Long fileSize;

    private String contentType;

    private Long uploadBy;

    private Date createTime;
}
