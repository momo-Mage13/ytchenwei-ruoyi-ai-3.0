package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 实训项目对象 edu_training（含任务书与指导书，关卡见 edu_training_stage）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_training")
public class EduTraining extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 实训名称 */
    private String name;

    /** 实训简介 */
    private String intro;

    /** 任务书（富文本HTML） */
    private String taskBook;

    /** 指导书（富文本HTML） */
    private String guideBook;

    /** 通关模式 0自由 1闯关（前一关通过才解锁下一关） */
    private Integer gateMode;

    /** 难度 1-初级 2-中级 3-高级 */
    private Integer difficulty;

    /** 建议学时 */
    private Integer hours;

    /** 排序 */
    private Integer sortOrder;

    /** 状态 0草稿 1已发布 2已归档 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;
}
