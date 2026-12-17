package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/** 课程项目视图 */
@Data
public class EduProjectVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long courseId;
    private String courseName;
    private Long teacherId;
    private String name;
    private String description;
    private String requirement;
    private Date startTime;
    private Date deadline;
    /** 0招募 1进行中 2已结项 */
    private Integer status;
    private Integer memberCount;
    private Integer deliverableCount;
    /** 当前用户是否已加入 */
    private Boolean joined;
    /** 当前用户在团队中的角色 */
    private String myRole;
    private Date createTime;
}
