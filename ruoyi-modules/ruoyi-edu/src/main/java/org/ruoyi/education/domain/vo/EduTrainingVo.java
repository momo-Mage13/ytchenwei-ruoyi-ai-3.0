package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduTraining;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 实训项目视图对象
 */
@Data
@AutoMapper(target = EduTraining.class)
public class EduTrainingVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long courseId;

    private String name;

    private String intro;

    private String taskBook;

    private String guideBook;

    private Integer gateMode;

    private Integer difficulty;

    private Integer hours;

    private Integer sortOrder;

    private Integer status;

    private Date createTime;

    private Date updateTime;
}
