package org.ruoyi.system.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.system.domain.EduStudent;

/**
 * 学生业务对象 edu_student
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduStudent.class, reverseConvertGenerate = false)
public class EduStudentBo extends BaseEntity {

    /**
     * 主键ID
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 学号（唯一）
     */
    @NotBlank(message = "学号不能为空", groups = { AddGroup.class, EditGroup.class })
    private String studentNo;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 性别
     */
    private Integer gender;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 班级
     */
    private String clazz;

    /**
     * 专业
     */
    private String major;

    /**
     * 家庭住址
     */
    private String address;

    /**
     * 状态 0-正常 1-禁用 2-毕业
     */
    private String status;

    /**
     * 绑定的系统用户ID
     */
    private Long userId;

}
