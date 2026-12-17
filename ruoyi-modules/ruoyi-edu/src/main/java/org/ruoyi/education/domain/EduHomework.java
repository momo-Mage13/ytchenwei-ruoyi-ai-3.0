package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.util.Date;

/**
 * 编程作业对象 edu_homework（重建旧表：发布→学生提交代码→自动判分→教师批阅）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_homework")
public class EduHomework extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 作业标题 */
    private String title;

    /** 作业说明（要求与提示，富文本HTML） */
    private String description;

    /** 起始代码模板 */
    private String starterCode;

    /** 关联知识点ID（逗号分隔） */
    private String knowledgePoints;

    /** 开始时间 */
    private Date startTime;

    /** 截止时间 */
    private Date deadline;

    /** 状态 0草稿 1已发布 2已截止 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;

    /**
     * 编程语言（c/cpp/java/python，默认c）
     */
    private String language;

    /** 作业要求附件ID串（逗号分隔，教师上传，学生可下载） */
    private String attachmentIds;
}
