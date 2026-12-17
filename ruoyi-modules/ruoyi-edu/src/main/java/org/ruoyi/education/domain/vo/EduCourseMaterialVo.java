package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduCourseMaterial;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 课程配套资料视图对象（fileName/fileSize/contentType 由服务层从附件信息富化）
 */
@Data
@AutoMapper(target = EduCourseMaterial.class)
public class EduCourseMaterialVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long courseId;

    /** 分类（courseware/lesson_plan/textbook/other） */
    private String category;

    private String title;

    private Long attachmentId;

    private Integer sort;

    private Date createTime;

    /** 附件原始文件名（富化） */
    private String fileName;

    /** 附件大小（富化） */
    private Long fileSize;

    /** 附件MIME（富化） */
    private String contentType;
}
