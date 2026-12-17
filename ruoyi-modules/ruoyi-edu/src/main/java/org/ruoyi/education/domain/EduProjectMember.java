package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 项目成员 edu_project_member
 */
@Data
@TableName("edu_project_member")
public class EduProjectMember implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long projectId;

    private Long studentId;

    /** leader / member */
    private String role;

    private String contributionDesc;

    private Date joinTime;
}
