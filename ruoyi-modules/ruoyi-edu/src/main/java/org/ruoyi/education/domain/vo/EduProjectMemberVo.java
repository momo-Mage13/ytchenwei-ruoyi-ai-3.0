package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/** 项目成员视图 */
@Data
public class EduProjectMemberVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long projectId;
    private Long studentId;
    private String studentName;
    private String role;
    private String contributionDesc;
    private Date joinTime;
}
