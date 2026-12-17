package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 课程配套资料对象 edu_course_material（课件/教案/教材，每行挂一个附件）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_course_material")
public class EduCourseMaterial extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 分类（courseware课件/lesson_plan教案/textbook教材/other其他） */
    private String category;

    /** 资料标题 */
    private String title;

    /** 附件ID（edu_attachment.id） */
    private Long attachmentId;

    /** 排序 */
    private Integer sort;
}
