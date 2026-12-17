package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 学习计划步骤对象 edu_learning_path_step（步骤可关联具体学习活动，关联项完成状态由学习记录自动同步）
 */
@Data
@TableName("edu_learning_path_step")
public class EduLearningPathStep implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 学习计划ID */
    private Long pathId;

    /** 步骤序号 */
    private Integer stepNo;

    /** 步骤标题 */
    private String title;

    /** 活动类型 0阅读 1练习(题目ID) 2实训(关卡ID) 3作业(作业ID) 4答疑 5自定义 */
    private Integer activityType;

    /** 关联活动ID（无关联为空） */
    private Long activityId;

    /** 是否随活动完成自动同步 0手动打卡 1自动同步 */
    private Integer autoSync;

    /** 状态 0未完成 1已完成 */
    private Integer status;

    /** 完成时间 */
    private Date completedTime;

    /** 创建时间 */
    private Date createTime;
}
