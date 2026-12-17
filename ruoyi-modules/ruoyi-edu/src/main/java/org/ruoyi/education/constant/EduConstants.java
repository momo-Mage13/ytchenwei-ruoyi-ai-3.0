package org.ruoyi.education.constant;

/**
 * 教学模块常量：统一业务类型（用例/提交记录均按此路由判分管线）
 */
public final class EduConstants {

    private EduConstants() {
    }

    /** 提交业务类型：1自由诊断 */
    public static final String SUBMIT_DIAGNOSIS = "1";
    /** 提交业务类型：2作业 */
    public static final String SUBMIT_HOMEWORK = "2";
    /** 提交业务类型：3练习编程题 */
    public static final String SUBMIT_EXERCISE = "3";
    /** 提交业务类型：4实训关卡 */
    public static final String SUBMIT_TRAINING = "4";

    /** 用例业务类型：2作业 */
    public static final String CASE_HOMEWORK = "2";
    /** 用例业务类型：3练习编程题 */
    public static final String CASE_EXERCISE = "3";
    /** 用例业务类型：4实训关卡 */
    public static final String CASE_TRAINING = "4";

    /** 提交状态：0待判分 */
    public static final Integer SUBMIT_STATUS_PENDING = 0;
    /** 提交状态：1已判分 */
    public static final Integer SUBMIT_STATUS_JUDGED = 1;
    /** 提交状态：2已批阅 */
    public static final Integer SUBMIT_STATUS_REVIEWED = 2;

    /** 实训关卡通过状态（学生维度）：0未开始 1进行中 2已通过 */
    public static final Integer STAGE_STATUS_TODO = 0;
    public static final Integer STAGE_STATUS_DOING = 1;
    public static final Integer STAGE_STATUS_PASSED = 2;

    /** 发布状态：0草稿 1已发布 2已归档 */
    public static final Integer STATUS_DRAFT = 0;
    public static final Integer STATUS_PUBLISHED = 1;
    public static final Integer STATUS_ARCHIVED = 2;

    /** 学习计划步骤活动类型：0阅读 1练习题 2实训关卡 3作业 4答疑 5自定义 */
    public static final Integer PATH_ACTIVITY_READ = 0;
    public static final Integer PATH_ACTIVITY_EXERCISE = 1;
    public static final Integer PATH_ACTIVITY_STAGE = 2;
    public static final Integer PATH_ACTIVITY_HOMEWORK = 3;
    public static final Integer PATH_ACTIVITY_QA = 4;
    public static final Integer PATH_ACTIVITY_CUSTOM = 5;

    /** 学习计划步骤状态：0未完成 1已完成 */
    public static final Integer PATH_STEP_TODO = 0;
    public static final Integer PATH_STEP_DONE = 1;
}
