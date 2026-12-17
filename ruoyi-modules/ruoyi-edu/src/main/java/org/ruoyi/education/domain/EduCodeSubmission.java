package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 统一代码提交记录对象 edu_code_submission（学习档案主表：biz_type 1自由诊断 2作业 3练习 4实训关卡）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_code_submission")
public class EduCodeSubmission extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 提交人用户ID */
    private Long userId;

    /** 课程ID */
    private Long courseId;

    /** 业务类型 1自由诊断 2作业 3练习 4实训关卡 */
    private Integer bizType;

    /** 业务ID（作业ID/题目ID/关卡ID；自由诊断为0） */
    private Long bizId;

    /** 提交代码 */
    private String code;

    /** 语言（默认c） */
    private String language;

    /** 编译与运行日志 */
    private String compileLog;

    /** 逐用例判分结果JSON：[{name,passed,stdout,diff}] */
    private String judgeJson;

    /** 客观分（用例加权通过率×100） */
    private BigDecimal objectiveScore;

    /** AI质量分 */
    private BigDecimal aiScore;

    /** AI评语 */
    private String aiComment;

    /** 综合分（客观×0.6+AI×0.4，教师未覆盖时即最终分） */
    private BigDecimal finalScore;

    /** 教师评分（覆盖综合分） */
    private BigDecimal teacherScore;

    /** 教师评语 */
    private String teacherComment;

    /** 状态 0待判分 1已判分 2已批阅 */
    private Integer status;

    /** 提交附件ID串（逗号分隔，源码包/文档/截图） */
    private String attachmentIds;

    /** 提交时间 */
    private Date submitTime;

    /** 批阅时间 */
    private Date reviewTime;
}
