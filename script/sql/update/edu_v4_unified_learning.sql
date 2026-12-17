-- ============================================================================
-- edu_v4_unified_learning.sql
-- 程序设计课程小助理 · 统一学习过程管理平台（课程中心→三类活动→能力服务→学习档案）
-- 幂等脚本：可重复执行
--   菜单只动 1977% 段；edu_homework 为无代码引用旧表，直接重建
-- ============================================================================

SET NAMES utf8mb4;

-- ----------------------------------------------------------------------------
-- 一、表结构
-- ----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS edu_knowledge_point (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    course_id   BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    category    VARCHAR(50)  DEFAULT NULL,
    sort_order  INT          DEFAULT 0,
    status      TINYINT      DEFAULT 0,
    create_dept BIGINT       DEFAULT NULL,
    create_by   BIGINT       DEFAULT NULL,
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_by   BIGINT       DEFAULT NULL,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted  TINYINT(1)   NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程知识点（练习/实训/诊断/学情聚合纽带）';

CREATE TABLE IF NOT EXISTS edu_training (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    course_id   BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    intro       VARCHAR(500) DEFAULT NULL,
    task_book   LONGTEXT,
    guide_book  LONGTEXT,
    gate_mode   TINYINT      DEFAULT 0,
    difficulty  TINYINT      DEFAULT 1,
    hours       INT          DEFAULT NULL,
    sort_order  INT          DEFAULT 0,
    status      TINYINT      DEFAULT 0,
    create_dept BIGINT       DEFAULT NULL,
    create_by   BIGINT       DEFAULT NULL,
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_by   BIGINT       DEFAULT NULL,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted  TINYINT(1)   NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实训项目（任务书+指导书）';

CREATE TABLE IF NOT EXISTS edu_training_stage (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    training_id      BIGINT       NOT NULL,
    name             VARCHAR(100) NOT NULL,
    description      LONGTEXT,
    guidance         LONGTEXT,
    starter_code     TEXT,
    knowledge_points VARCHAR(500) DEFAULT NULL,
    pass_score       INT          DEFAULT 60,
    sort_order       INT          DEFAULT 0,
    status           TINYINT      DEFAULT 1,
    create_dept      BIGINT       DEFAULT NULL,
    create_by        BIGINT       DEFAULT NULL,
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_by        BIGINT       DEFAULT NULL,
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted       TINYINT(1)   NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_training (training_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实训关卡（闯关制分步任务）';

CREATE TABLE IF NOT EXISTS edu_judge_case (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    biz_type        TINYINT      NOT NULL,
    biz_id          BIGINT       NOT NULL,
    name            VARCHAR(100) NOT NULL,
    input_text      TEXT,
    expected_output TEXT,
    score_weight    DECIMAL(5,2) DEFAULT 1.00,
    sort_order      INT          DEFAULT 0,
    status          TINYINT      DEFAULT 1,
    create_dept     BIGINT       DEFAULT NULL,
    create_by       BIGINT       DEFAULT NULL,
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_by       BIGINT       DEFAULT NULL,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted      TINYINT(1)   NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_biz (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一测试用例（2作业 3练习 4实训关卡；期望输出严禁下发学生端）';

DROP TABLE IF EXISTS edu_homework;
CREATE TABLE edu_homework (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    course_id        BIGINT       NOT NULL,
    title            VARCHAR(200) NOT NULL,
    description      LONGTEXT,
    starter_code     TEXT,
    knowledge_points VARCHAR(500) DEFAULT NULL,
    start_time       DATETIME     DEFAULT NULL,
    deadline         DATETIME     DEFAULT NULL,
    status           TINYINT      DEFAULT 0,
    create_dept      BIGINT       DEFAULT NULL,
    create_by        BIGINT       DEFAULT NULL,
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_by        BIGINT       DEFAULT NULL,
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted       TINYINT(1)   NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='编程作业（重建：发布→提交→自动判分→教师批阅）';

CREATE TABLE IF NOT EXISTS edu_question (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    course_id        BIGINT       NOT NULL,
    type             TINYINT      NOT NULL,
    title            TEXT         NOT NULL,
    options_json     JSON         DEFAULT NULL,
    answer           VARCHAR(500) DEFAULT NULL,
    analysis         TEXT,
    starter_code     TEXT,
    knowledge_points VARCHAR(500) DEFAULT NULL,
    difficulty       TINYINT      DEFAULT 1,
    status           TINYINT      DEFAULT 1,
    create_dept      BIGINT       DEFAULT NULL,
    create_by        BIGINT       DEFAULT NULL,
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_by        BIGINT       DEFAULT NULL,
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted       TINYINT(1)   NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_course (course_id),
    KEY idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练习题（1单选 2编程）';

CREATE TABLE IF NOT EXISTS edu_code_submission (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    user_id         BIGINT       NOT NULL,
    course_id       BIGINT       DEFAULT NULL,
    biz_type        TINYINT      NOT NULL,
    biz_id          BIGINT       NOT NULL DEFAULT 0,
    code            LONGTEXT,
    language        VARCHAR(20)  DEFAULT 'c',
    compile_log     TEXT,
    judge_json      TEXT,
    objective_score DECIMAL(5,2) DEFAULT NULL,
    ai_score        DECIMAL(5,2) DEFAULT NULL,
    ai_comment      TEXT,
    final_score     DECIMAL(5,2) DEFAULT NULL,
    teacher_score   DECIMAL(5,2) DEFAULT NULL,
    teacher_comment TEXT,
    status          TINYINT      DEFAULT 0,
    submit_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    review_time     DATETIME     DEFAULT NULL,
    create_dept     BIGINT       DEFAULT NULL,
    create_by       BIGINT       DEFAULT NULL,
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_by       BIGINT       DEFAULT NULL,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    KEY idx_course (course_id),
    KEY idx_biz (biz_type, biz_id),
    KEY idx_submit_time (submit_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一代码提交记录（学习档案主表 1诊断 2作业 3练习 4实训关卡）';

CREATE TABLE IF NOT EXISTS edu_answer_record (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    user_id      BIGINT       NOT NULL,
    course_id    BIGINT       DEFAULT NULL,
    question_id  BIGINT       NOT NULL,
    answer       VARCHAR(500) DEFAULT NULL,
    is_correct   TINYINT      DEFAULT 0,
    score        DECIMAL(5,2) DEFAULT NULL,
    answer_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    KEY idx_question (question_id),
    KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选择题作答记录';

CREATE TABLE IF NOT EXISTS edu_learning_path_step (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    path_id        BIGINT       NOT NULL,
    step_no        INT          DEFAULT 1,
    title          VARCHAR(200) NOT NULL,
    activity_type  TINYINT      DEFAULT 5,
    activity_id    BIGINT       DEFAULT NULL,
    auto_sync      TINYINT      DEFAULT 1,
    status         TINYINT      DEFAULT 0,
    completed_time DATETIME     DEFAULT NULL,
    create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_path (path_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习计划步骤（关联具体学习活动，自动同步完成状态）';

CREATE TABLE IF NOT EXISTS edu_course_grade_config (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    course_id       BIGINT       NOT NULL,
    homework_weight DECIMAL(5,2) DEFAULT 40.00,
    training_weight DECIMAL(5,2) DEFAULT 40.00,
    practice_weight DECIMAL(5,2) DEFAULT 20.00,
    update_by       BIGINT       DEFAULT NULL,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程期末成绩权重配置';

-- edu_student 增加系统用户绑定列（幂等）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'edu_student' AND COLUMN_NAME = 'user_id');
SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE edu_student ADD COLUMN user_id BIGINT DEFAULT NULL, ADD KEY idx_user_id (user_id)',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ----------------------------------------------------------------------------
-- 二、菜单（清理旧1977%段 → 对齐已有菜单 → 插入新树）
-- ----------------------------------------------------------------------------

DELETE FROM sys_menu WHERE menu_id LIKE '1977%';

-- 课程/学生菜单权限对齐后端实际权限码
UPDATE sys_menu SET perms = 'edu:course:list'  WHERE menu_id = 2012;
UPDATE sys_menu SET perms = 'edu:course:query' WHERE menu_id = 2013;
UPDATE sys_menu SET perms = 'edu:course:add'   WHERE menu_id = 2014;
UPDATE sys_menu SET perms = 'edu:course:edit'  WHERE menu_id = 2015;
UPDATE sys_menu SET perms = 'edu:course:remove'WHERE menu_id = 2016;
UPDATE sys_menu SET perms = 'edu:course:export'WHERE menu_id = 2017;
UPDATE sys_menu SET perms = 'edu:student:list'  WHERE menu_id = 2018;
UPDATE sys_menu SET perms = 'edu:student:query' WHERE menu_id = 2019;
UPDATE sys_menu SET perms = 'edu:student:add'   WHERE menu_id = 2020;
UPDATE sys_menu SET perms = 'edu:student:edit'  WHERE menu_id = 2021;
UPDATE sys_menu SET perms = 'edu:student:remove'WHERE menu_id = 2022;
UPDATE sys_menu SET perms = 'edu:student:export'WHERE menu_id = 2023;

-- 作业管理改造为真实编程作业管理页
UPDATE sys_menu SET component = 'edu/homework/index', perms = 'education:homework:list', menu_name = '作业管理'
WHERE menu_id = 2074027913099472897;

-- 教师端新页面（挂在 教学管理 2073682829139914754 下）
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time) VALUES
(1977000000000000100, '知识点管理', 2073682829139914754, 7, 'knowledge-point', 'edu/knowledge-point/index', 1, 0, 'C', '0', '0', 'education:knowledgePoint:list', 'education', 1, NOW()),
(1977000000000000101, '知识点查询', 1977000000000000100, 1, '#', '', 1, 0, 'F', '0', '0', 'education:knowledgePoint:query', '#', 1, NOW()),
(1977000000000000102, '知识点新增', 1977000000000000100, 2, '#', '', 1, 0, 'F', '0', '0', 'education:knowledgePoint:add', '#', 1, NOW()),
(1977000000000000103, '知识点修改', 1977000000000000100, 3, '#', '', 1, 0, 'F', '0', '0', 'education:knowledgePoint:edit', '#', 1, NOW()),
(1977000000000000104, '知识点删除', 1977000000000000100, 4, '#', '', 1, 0, 'F', '0', '0', 'education:knowledgePoint:remove', '#', 1, NOW()),
(1977000000000000110, '题库管理', 2073682829139914754, 8, 'question', 'edu/question/index', 1, 0, 'C', '0', '0', 'education:question:list', 'education', 1, NOW()),
(1977000000000000111, '题库查询', 1977000000000000110, 1, '#', '', 1, 0, 'F', '0', '0', 'education:question:query', '#', 1, NOW()),
(1977000000000000112, '题库新增', 1977000000000000110, 2, '#', '', 1, 0, 'F', '0', '0', 'education:question:add', '#', 1, NOW()),
(1977000000000000113, '题库修改', 1977000000000000110, 3, '#', '', 1, 0, 'F', '0', '0', 'education:question:edit', '#', 1, NOW()),
(1977000000000000114, '题库删除', 1977000000000000110, 4, '#', '', 1, 0, 'F', '0', '0', 'education:question:remove', '#', 1, NOW()),
(1977000000000000120, '实训管理', 2073682829139914754, 9, 'training-admin', 'edu/training-admin/index', 1, 0, 'C', '0', '0', 'education:training:list', 'education', 1, NOW()),
(1977000000000000121, '实训查询', 1977000000000000120, 1, '#', '', 1, 0, 'F', '0', '0', 'education:training:query', '#', 1, NOW()),
(1977000000000000122, '实训新增', 1977000000000000120, 2, '#', '', 1, 0, 'F', '0', '0', 'education:training:add', '#', 1, NOW()),
(1977000000000000123, '实训修改', 1977000000000000120, 3, '#', '', 1, 0, 'F', '0', '0', 'education:training:edit', '#', 1, NOW()),
(1977000000000000124, '实训删除', 1977000000000000120, 4, '#', '', 1, 0, 'F', '0', '0', 'education:training:remove', '#', 1, NOW()),
(1977000000000000125, '实训发布', 1977000000000000120, 5, '#', '', 1, 0, 'F', '0', '0', 'education:training:publish', '#', 1, NOW()),
(1977000000000000126, '实训复核', 1977000000000000120, 6, '#', '', 1, 0, 'F', '0', '0', 'education:training:review', '#', 1, NOW()),
(1977000000000000130, '批阅中心', 2073682829139914754, 10, 'review', 'edu/review/index', 1, 0, 'C', '0', '0', 'education:homework:review', 'edit', 1, NOW()),
(1977000000000000140, '学情分析', 2073682829139914754, 11, 'analytics', 'edu/analytics/index', 1, 0, 'C', '0', '0', 'education:analytics:list', 'chart', 1, NOW()),
(1977000000000000141, '学情查询', 1977000000000000140, 1, '#', '', 1, 0, 'F', '0', '0', 'education:analytics:query', '#', 1, NOW()),
(1977000000000000150, '期末汇总', 2073682829139914754, 12, 'gradebook', 'edu/gradebook/index', 1, 0, 'C', '0', '0', 'education:gradebook:list', 'education', 1, NOW()),
(1977000000000000151, '成绩册查询', 1977000000000000150, 1, '#', '', 1, 0, 'F', '0', '0', 'education:gradebook:query', '#', 1, NOW()),
(1977000000000000152, '成绩册导出', 1977000000000000150, 2, '#', '', 1, 0, 'F', '0', '0', 'education:gradebook:export', '#', 1, NOW());

-- 作业管理按钮 + 课程/学生补充按钮（AI大纲、学生导入）
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time) VALUES
(1977000000000000160, '作业查询', 2074027913099472897, 1, '#', '', 1, 0, 'F', '0', '0', 'education:homework:query', '#', 1, NOW()),
(1977000000000000161, '作业新增', 2074027913099472897, 2, '#', '', 1, 0, 'F', '0', '0', 'education:homework:add', '#', 1, NOW()),
(1977000000000000162, '作业修改', 2074027913099472897, 3, '#', '', 1, 0, 'F', '0', '0', 'education:homework:edit', '#', 1, NOW()),
(1977000000000000163, '作业删除', 2074027913099472897, 4, '#', '', 1, 0, 'F', '0', '0', 'education:homework:remove', '#', 1, NOW()),
(1977000000000000164, '作业发布', 2074027913099472897, 5, '#', '', 1, 0, 'F', '0', '0', 'education:homework:publish', '#', 1, NOW()),
(1977000000000000165, '作业批阅', 2074027913099472897, 6, '#', '', 1, 0, 'F', '0', '0', 'education:homework:review', '#', 1, NOW()),
(1977000000000000170, 'AI大纲生成', 2012, 6, '#', '', 1, 0, 'F', '0', '0', 'edu:course:generateOutline', '#', 1, NOW()),
(1977000000000000171, '学生导入', 2018, 6, '#', '', 1, 0, 'F', '0', '0', 'edu:student:import', '#', 1, NOW());

-- 学生工作台
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time) VALUES
(1977000000000000200, '学生工作台', 0, 12, 'student', NULL, 1, 0, 'M', '0', '0', '', 'people', 1, NOW()),
(1977000000000000210, '学习首页', 1977000000000000200, 1, 'home', 'edu/home/index', 1, 0, 'C', '0', '0', 'education:analytics:my', 'home', 1, NOW()),
(1977000000000000220, '实训中心', 1977000000000000200, 2, 'training', 'edu/training/center', 1, 0, 'C', '0', '0', 'education:training:my', 'education', 1, NOW()),
(1977000000000000221, '实训工作台', 1977000000000000200, 3, 'workbench', 'edu/training/workbench', 1, 0, 'C', '1', '0', 'education:training:my', '#', 1, NOW()),
(1977000000000000230, '我的作业', 1977000000000000200, 4, 'homework-mine', 'edu/homework-mine/index', 1, 0, 'C', '0', '0', 'education:homework:my', 'form', 1, NOW()),
(1977000000000000240, '题库练习', 1977000000000000200, 5, 'practice', 'edu/practice/index', 1, 0, 'C', '0', '0', 'education:exercise:practice', 'list', 1, NOW()),
(1977000000000000250, '代码诊断', 1977000000000000200, 6, 'diagnose', 'edu/diagnose/index', 1, 0, 'C', '0', '0', 'education:diagnosis:my', 'monitor', 1, NOW()),
(1977000000000000260, '智能答疑', 1977000000000000200, 7, 'qa', 'edu/qa/index', 1, 0, 'C', '0', '0', 'teaching:qa:ask', 'message', 1, NOW()),
(1977000000000000270, '学习计划', 1977000000000000200, 8, 'plan', 'edu/plan/index', 1, 0, 'C', '0', '0', 'education:learningPath:my', 'time', 1, NOW()),
(1977000000000000280, '成长档案', 1977000000000000200, 9, 'profile', 'edu/profile/index', 1, 0, 'C', '0', '0', 'education:analytics:my', 'star', 1, NOW());

-- ----------------------------------------------------------------------------
-- 三、角色与授权
-- ----------------------------------------------------------------------------

DELETE FROM sys_role_menu WHERE role_id IN (100, 101);
DELETE FROM sys_user_role WHERE role_id IN (100, 101);
DELETE FROM sys_role WHERE role_id IN (100, 101);

INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark) VALUES
(100, '教师角色', 'teacher', 3, '1', 1, 1, '0', '0', 1, NOW(), '程序设计课程小助理·教师工作台'),
(101, '学生角色', 'student', 4, '5', 1, 1, '0', '0', 1, NOW(), '程序设计课程小助理·学生工作台');

-- 教师角色：教学管理下全部教师功能页与按钮
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100, 2073682829139914754),
(100, 2012), (100, 2013), (100, 2014), (100, 2015), (100, 2016), (100, 2017), (100, 1977000000000000170),
(100, 2018), (100, 2019), (100, 2020), (100, 2021), (100, 2022), (100, 2023), (100, 1977000000000000171),
(100, 2073690749609054210),
(100, 2074027664821841922),
(100, 2074027913099472897),
(100, 1977000000000000160), (100, 1977000000000000161), (100, 1977000000000000162), (100, 1977000000000000163), (100, 1977000000000000164), (100, 1977000000000000165),
(100, 1977000000000000100), (100, 1977000000000000101), (100, 1977000000000000102), (100, 1977000000000000103), (100, 1977000000000000104),
(100, 1977000000000000110), (100, 1977000000000000111), (100, 1977000000000000112), (100, 1977000000000000113), (100, 1977000000000000114),
(100, 1977000000000000120), (100, 1977000000000000121), (100, 1977000000000000122), (100, 1977000000000000123), (100, 1977000000000000124), (100, 1977000000000000125), (100, 1977000000000000126),
(100, 1977000000000000130),
(100, 1977000000000000140), (100, 1977000000000000141),
(100, 1977000000000000150), (100, 1977000000000000151), (100, 1977000000000000152);

-- 学生角色：学生工作台
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(101, 1977000000000000200),
(101, 1977000000000000210), (101, 1977000000000000220), (101, 1977000000000000221),
(101, 1977000000000000230), (101, 1977000000000000240), (101, 1977000000000000250),
(101, 1977000000000000260), (101, 1977000000000000270), (101, 1977000000000000280);

-- admin（角色1）同步补齐新菜单，保证管理员可见
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, m.menu_id FROM sys_menu m
WHERE (m.menu_id LIKE '1977%' OR m.menu_id IN (2012, 2013, 2014, 2015, 2016, 2017, 2018, 2019, 2020, 2021, 2022, 2023))
  AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = 1 AND rm.menu_id = m.menu_id);

-- ----------------------------------------------------------------------------
-- 四、演示用户（密码同admin）
-- ----------------------------------------------------------------------------

DELETE FROM sys_user_role WHERE user_id IN (100, 101);
DELETE FROM sys_user WHERE user_id IN (100, 101);

INSERT INTO sys_user (user_id, tenant_id, user_name, nick_name, user_type, password, status, del_flag, create_by, create_time)
SELECT 100, '000000', 'teacher01', '王老师', 'sys_user', u.password, '0', '0', 1, NOW() FROM sys_user u WHERE u.user_id = 1;
INSERT INTO sys_user (user_id, tenant_id, user_name, nick_name, user_type, password, status, del_flag, create_by, create_time)
SELECT 101, '000000', 'student01', '张小明', 'sys_user', u.password, '0', '0', 1, NOW() FROM sys_user u WHERE u.user_id = 1;

INSERT INTO sys_user_role (user_id, role_id) VALUES (100, 100), (101, 101);

-- ----------------------------------------------------------------------------
-- 五、业务种子数据（演示课程：C语言程序设计）
-- ----------------------------------------------------------------------------

DELETE FROM edu_course WHERE id = 9200000000000002001;
INSERT INTO edu_course (id, course_code, course_name, course_intro, course_category, difficulty, teacher, course_hour, course_target, status, create_by) VALUES
(9200000000000002001, 'CLANG101', 'C语言程序设计',
 'C语言程序设计是软件工程技术专业的专业基础课，涵盖数据类型、控制结构、函数、数组、指针、结构体与文件操作，采用项目导向、人机协同的教学模式，注重编程实践与工程素养训练。',
 '专业基础课', 1, '陈伟', 180, '掌握结构化程序设计方法，具备运用AI编程工具进行系统开发与人机协同开发的能力', 1, 1);

-- 学生张小明绑定系统用户student01并选修C语言课程
DELETE FROM edu_student WHERE id = 9200000000000001001;
INSERT INTO edu_student (id, student_no, name, gender, clazz, major, status, user_id)
SELECT 9200000000000001001, '2024010101', '张小明', 1, '软件工程2401班', '软件工程技术', 0, u.user_id
FROM sys_user u WHERE u.user_name = 'student01';

DELETE FROM edu_enrollment WHERE id = 9200000000000001002;
INSERT INTO edu_enrollment (id, student_id, course_id, enroll_time, status)
VALUES (9200000000000001002, 9200000000000001001, 9200000000000002001, NOW(), '1');

-- 知识点字典（12个）
DELETE FROM edu_knowledge_point WHERE course_id = 9200000000000002001;
INSERT INTO edu_knowledge_point (id, course_id, name, category, sort_order, status, create_by) VALUES
(9200000000000003001, 9200000000000002001, '顺序结构与基本输入输出', '基础语法',  1, 0, 1),
(9200000000000003002, 9200000000000002001, '分支结构',               '流程控制',  2, 0, 1),
(9200000000000003003, 9200000000000002001, '循环结构',               '流程控制',  3, 0, 1),
(9200000000000003004, 9200000000000002001, '函数',                   '模块化设计', 4, 0, 1),
(9200000000000003005, 9200000000000002001, '数组',                   '构造类型',  5, 0, 1),
(9200000000000003006, 9200000000000002001, '字符串',                 '构造类型',  6, 0, 1),
(9200000000000003007, 9200000000000002001, '指针',                   '指针',      7, 0, 1),
(9200000000000003008, 9200000000000002001, '结构体',                 '构造类型',  8, 0, 1),
(9200000000000003009, 9200000000000002001, '文件操作',               '文件',      9, 0, 1),
(9200000000000003010, 9200000000000002001, '编译预处理',             '基础语法', 10, 0, 1),
(9200000000000003011, 9200000000000002001, '综合应用',               '综合',     11, 0, 1),
(9200000000000003012, 9200000000000002001, '排序与查找算法',         '算法基础', 12, 0, 1);

-- 练习题：单选10道
DELETE FROM edu_question WHERE course_id = 9200000000000002001;
INSERT INTO edu_question (id, course_id, type, title, options_json, answer, analysis, knowledge_points, difficulty, status, create_by) VALUES
(9200000000000004001, 9200000000000002001, 1, '下列选项中，属于合法C语言标识符的是（  ）',
 '["A. 2abc","B. int","C. _total","D. a-b"]', 'C', '标识符只能由字母、数字、下划线组成，且不能以数字开头，不能使用关键字。', '9200000000000003001', 1, 1, 1),
(9200000000000004002, 9200000000000002001, 1, '已有定义 int a = 5;，则表达式 a / 2 的值是（  ）',
 '["A. 2.5","B. 2","C. 3","D. 1"]', 'B', '两个整型相除结果仍为整型，向零取整，5/2=2。', '9200000000000003001', 1, 1, 1),
(9200000000000004003, 9200000000000002001, 1, '关于if...else语句，下列说法正确的是（  ）',
 '["A. else总是与它前面最近的、未配对的if配对","B. else必须与第一个if配对","C. 一个if只能对应两个else","D. else后面不能紧跟if语句"]', 'A',
 'C语言规定：else与它前面最近的、尚未与else配对的if配对，与书写缩进无关。', '9200000000000003002', 1, 1, 1),
(9200000000000004004, 9200000000000002001, 1, '语句 for(i=0;i<10;i++) 的循环体共执行多少次（  ）',
 '["A. 9次","B. 10次","C. 11次","D. 无限次"]', 'B', 'i从0到9，条件成立10次，循环体执行10次。', '9200000000000003003', 1, 1, 1),
(9200000000000004005, 9200000000000002001, 1, 'while(x) 中的循环条件等价于（  ）',
 '["A. x == 0","B. x != 0","C. x == 1","D. !x"]', 'B', '非0即为真，while(x)即x不等于0时循环。', '9200000000000003003', 1, 1, 1),
(9200000000000004006, 9200000000000002001, 1, '已有定义 int a[10];，数组元素下标的合法范围是（  ）',
 '["A. 1到10","B. 0到10","C. 0到9","D. 1到9"]', 'C', 'C语言数组下标从0开始，长度为10的数组下标范围是0~9。', '9200000000000003005', 1, 1, 1),
(9200000000000004007, 9200000000000002001, 1, '字符串"abcd"在内存中占用的字节数是（  ）',
 '["A. 3","B. 4","C. 5","D. 6"]', 'C', '4个字符加字符串结束符\0共5个字节。', '9200000000000003006', 1, 1, 1),
(9200000000000004008, 9200000000000002001, 1, '已有定义 int a = 10, *p = &a;，则 *p 的值是（  ）',
 '["A. 10","B. a的地址","C. p的地址","D. 不确定"]', 'A', '指针p指向a，*p即间接访问a，值为10。', '9200000000000003007', 1, 1, 1),
(9200000000000004009, 9200000000000002001, 1, '已有结构体定义 struct S { int x; char c; };，定义该结构体变量的正确语句是（  ）',
 '["A. struct S s;","B. S s;","C. struct s;","D. structure S s;"]', 'A', 'C语言中定义结构体变量须带struct关键字：struct S s;。', '9200000000000003008', 1, 1, 1),
(9200000000000004010, 9200000000000002001, 1, '以只读方式打开文本文件a.txt的正确调用是（  ）',
 '["A. fopen(\\"a.txt\\",\\"w\\")","B. fopen(\\"a.txt\\",\\"r\\")","C. open(\\"a.txt\\")","D. fopen(\\"a.txt\\",\\"rw\\")"]', 'B',
 '"r"表示以只读方式打开文本文件；"w"为只写，且会清空原文件。', '9200000000000003009', 1, 1, 1);

-- 练习题：编程4道（starter_code 中 \n 为换行）
INSERT INTO edu_question (id, course_id, type, title, options_json, answer, analysis, starter_code, knowledge_points, difficulty, status, create_by) VALUES
(9200000000000004011, 9200000000000002001, 2, '两数求和：从标准输入读入两个整数a和b（以空格分隔），输出它们的和。\n输入样例：3 5\n输出样例：8', NULL, '读入两个整数后按格式输出a+b', '考查scanf与printf的基本使用。',
 '#include <stdio.h>\nint main()\n{\n    int a, b;\n    /* TODO: 读入a,b，输出两数之和 */\n    return 0;\n}\n', '9200000000000003001', 1, 1, 1),
(9200000000000004012, 9200000000000002001, 2, '求最大值：从标准输入读入两个整数，输出较大的一个。\n输入样例：4 7\n输出样例：7', NULL, '用if语句比较两个整数并输出较大者', '考查if-else分支结构。',
 '#include <stdio.h>\nint main()\n{\n    int a, b;\n    /* TODO: 读入a,b，输出较大者 */\n    return 0;\n}\n', '9200000000000003002', 1, 1, 1),
(9200000000000004013, 9200000000000002001, 2, '奇偶判断：读入一个整数，奇数输出Odd，偶数输出Even。\n输入样例：7\n输出样例：Odd', NULL, '用取余运算判断奇偶', '考查取余运算符与分支结构。',
 '#include <stdio.h>\nint main()\n{\n    int n;\n    /* TODO: 读入n，奇数输出Odd，偶数输出Even */\n    return 0;\n}\n', '9200000000000003002', 1, 1, 1),
(9200000000000004014, 9200000000000002001, 2, '温度转换：读入华氏温度F（整数），输出对应摄氏温度C，保留两位小数。转换公式 C=(F-32)*5/9。\n输入样例：212\n输出样例：100.00', NULL, '按公式计算并按%.2f输出', '考查浮点运算与格式化输出。',
 '#include <stdio.h>\nint main()\n{\n    int f;\n    /* TODO: 读入f，输出摄氏温度，保留两位小数 */\n    return 0;\n}\n', '9200000000000003001', 2, 1, 1);

-- 编程题测试用例（biz_type=3）
DELETE FROM edu_judge_case WHERE biz_type = 3 AND biz_id BETWEEN 9200000000000004011 AND 9200000000000004014;
INSERT INTO edu_judge_case (id, biz_type, biz_id, name, input_text, expected_output, score_weight, sort_order, status, create_by) VALUES
(9200000000000005101, 3, 9200000000000004011, '一般用例', '3 5',   '8', 1.00, 1, 1, 1),
(9200000000000005102, 3, 9200000000000004011, '负数用例', '10 -4', '6', 1.00, 2, 1, 1),
(9200000000000005103, 3, 9200000000000004012, '前大后小', '9 3',  '9', 1.00, 1, 1, 1),
(9200000000000005104, 3, 9200000000000004012, '前小后大', '4 7',  '7', 1.00, 2, 1, 1),
(9200000000000005105, 3, 9200000000000004013, '奇数',     '7',    'Odd',  1.00, 1, 1, 1),
(9200000000000005106, 3, 9200000000000004013, '偶数',     '10',   'Even', 1.00, 2, 1, 1),
(9200000000000005107, 3, 9200000000000004014, '沸水温度', '212',  '100.00', 1.00, 1, 1, 1),
(9200000000000005108, 3, 9200000000000004014, '冰点温度', '32',   '0.00',   1.00, 2, 1, 1);

-- 演示作业：九九乘法表（biz_type=2 用例）
DELETE FROM edu_homework WHERE id = 9200000000000006001;
DELETE FROM edu_judge_case WHERE biz_type = 2 AND biz_id = 9200000000000006001;
INSERT INTO edu_homework (id, course_id, title, description, starter_code, knowledge_points, start_time, deadline, status, create_by) VALUES
(9200000000000006001, 9200000000000002001, '作业1：打印九九乘法表',
 '<p>编写程序输出九九乘法表左下三角。</p><p><b>输出格式要求（严格匹配）：</b>共9行，第i行输出j从1到i的乘法项，每项格式为jxi=积（x为小写字母x，=两侧无空格），项之间用一个空格分隔，行末无多余空格。</p><p>示例：第2行为 <code>1x2=2 2x2=4</code></p>',
 '#include <stdio.h>\nint main()\n{\n    /* TODO: 用双重循环输出九九乘法表 */\n    return 0;\n}\n',
 '9200000000000003003', '2026-10-01 00:00:00', '2026-12-31 23:59:59', 1, 1);
INSERT INTO edu_judge_case (id, biz_type, biz_id, name, input_text, expected_output, score_weight, sort_order, status, create_by) VALUES
(9200000000000006101, 2, 9200000000000006001, '完整乘法表', '',
 '1x1=1\n1x2=2 2x2=4\n1x3=3 2x3=6 3x3=9\n1x4=4 2x4=8 3x4=12 4x4=16\n1x5=5 2x5=10 3x5=15 4x5=20 5x5=25\n1x6=6 2x6=12 3x6=18 4x6=24 5x6=30 6x6=36\n1x7=7 2x7=14 3x7=21 4x7=28 5x7=35 6x7=42 7x7=49\n1x8=8 2x8=16 3x8=24 4x8=32 5x8=40 6x8=48 7x8=56 8x8=64\n1x9=9 2x9=18 3x9=27 4x9=36 5x9=45 6x9=54 7x9=63 8x9=72 9x9=81',
 1.00, 1, 1, 1);

-- 演示实训：学生成绩管理系统（闯关模式，3关）
DELETE FROM edu_judge_case WHERE biz_type = 4 AND biz_id IN (9200000000000007101, 9200000000000007102, 9200000000000007103);
DELETE FROM edu_training_stage WHERE training_id = 9200000000000007001;
DELETE FROM edu_training WHERE id = 9200000000000007001;

INSERT INTO edu_training (id, course_id, name, intro, task_book, guide_book, gate_mode, difficulty, hours, sort_order, status, create_by) VALUES
(9200000000000007001, 9200000000000002001, '学生成绩管理系统', '以控制台程序形式分关卡完成学生成绩管理系统的菜单框架、成绩录入统计与排序输出，体验完整的迭代开发过程。',
 '<h3>一、实训目标</h3><p>通过分关迭代的方式，完成一个学生成绩管理系统（控制台版）的核心功能，掌握顺序、分支、循环结构与数组的综合运用。</p><h3>二、任务总体说明</h3><p>系统共3个关卡：第1关实现菜单框架与基本交互；第2关实现成绩录入与统计（总和、平均分）；第3关实现成绩降序排序输出。每个关卡有明确的输入输出约定和自动评判用例，综合分达到60分即通过该关。</p><h3>三、考核方式</h3><p>每关提交C源代码，系统自动编译运行并逐用例评判，客观分（用例通过率）与AI代码质量分加权得到综合分；通关模式为闯关制，通过前一关才能解锁下一关。</p><h3>四、环境说明</h3><p>在线编译环境支持标准C（C89/C99），程序从标准输入读取数据，向标准输出写结果。</p>',
 '<h3>实训指导书</h3><p><b>第1关 菜单框架：</b>先打印两行固定菜单文本，再用scanf读入一个整数choice；choice为0输出Bye并结束，否则输出Menu shown。注意printf格式串与题目要求逐字符一致。</p><p><b>第2关 成绩录入与统计：</b>先读成绩个数n，再循环读入n个整数成绩并累加；平均值用浮点类型计算，输出保留两位小数，输出格式为sum=总和,avg=平均值。</p><p><b>第3关 成绩降序排序：</b>读入n及n个成绩存入数组，用选择排序或冒泡排序降序排列后依次输出，逗号分隔、无空格、末尾无逗号。</p><p>每一关都建议先在工作台用自定义输入运行验证，再提交判分；若编译失败，请仔细阅读编译日志定位语法错误。</p>',
 1, 2, 16, 1, 1, 1);

INSERT INTO edu_training_stage (id, training_id, name, description, guidance, starter_code, knowledge_points, pass_score, sort_order, status, create_by) VALUES
(9200000000000007101, 9200000000000007001, '第1关：菜单框架',
 '<p>程序启动后依次输出两行菜单：\n<code>=== Student Score System ===</code>\n<code>1.Add 2.List 0.Exit</code>\n然后读入一个整数choice（用户选项）。若choice为0，输出<code>Bye</code>并结束；否则输出<code>Menu shown</code>。</p><p>输入样例1：0 → 前两行菜单后输出Bye\n输入样例2：1 → 前两行菜单后输出Menu shown</p>',
 '<p>1）用两个printf输出菜单（注意换行符）；\n2）用scanf("%d",&choice)读入选项；\n3）if-else判断输出Bye或Menu shown。</p>',
 '#include <stdio.h>\nint main()\n{\n    int choice;\n    printf("=== Student Score System ===\\n");\n    printf("1.Add 2.List 0.Exit\\n");\n    scanf("%d", &choice);\n    /* TODO: choice为0输出Bye，否则输出Menu shown */\n    return 0;\n}\n',
 '9200000000000003001', 60, 1, 1, 1),
(9200000000000007102, 9200000000000007001, '第2关：成绩录入与统计',
 '<p>先读入成绩个数n（1≤n≤100），再读入n个整数成绩（0~100，空格分隔）。输出一行：<code>sum=S,avg=A</code>，S为总分（整数），A为平均分（保留两位小数）。</p><p>输入样例：3回车90 85 70 → 输出sum=245,avg=81.67</p>',
 '<p>1）定义数组和累加变量；\n2）for循环读入n个成绩并累加；\n3）平均值用double计算，printf("%.2f",avg)控制两位小数。</p>',
 '#include <stdio.h>\nint main()\n{\n    int n, i, score[100], sum = 0;\n    scanf("%d", &n);\n    for (i = 0; i < n; i++) {\n        /* TODO: 读入成绩并累加 */\n    }\n    /* TODO: 输出 sum=S,avg=A（avg保留两位小数） */\n    return 0;\n}\n',
 '9200000000000003005', 60, 2, 1, 1),
(9200000000000007103, 9200000000000007001, '第3关：成绩降序排序',
 '<p>读入成绩个数n（1≤n≤100）及n个整数成绩，将成绩按从大到小排序后输出在一行，用英文逗号分隔，末尾不换行不加逗号。</p><p>输入样例：5回车78 92 65 88 54 → 输出92,88,78,65,54</p>',
 '<p>1）读入n个成绩存入数组；\n2）双重循环冒泡或选择排序（降序）；\n3）循环输出，逗号只在元素之间输出。</p>',
 '#include <stdio.h>\nint main()\n{\n    int n, i, j, t, a[100];\n    scanf("%d", &n);\n    for (i = 0; i < n; i++) scanf("%d", &a[i]);\n    /* TODO: 降序排序并按逗号分隔输出 */\n    return 0;\n}\n',
 '9200000000000003012', 60, 3, 1, 1);

INSERT INTO edu_judge_case (id, biz_type, biz_id, name, input_text, expected_output, score_weight, sort_order, status, create_by) VALUES
(9200000000000007201, 4, 9200000000000007101, '选择退出', '0', '=== Student Score System ===\n1.Add 2.List 0.Exit\nBye', 1.00, 1, 1, 1),
(9200000000000007202, 4, 9200000000000007101, '选择其他', '1', '=== Student Score System ===\n1.Add 2.List 0.Exit\nMenu shown', 1.00, 2, 1, 1),
(9200000000000007203, 4, 9200000000000007102, '三个成绩', '3\n90 85 70', 'sum=245,avg=81.67', 1.00, 1, 1, 1),
(9200000000000007204, 4, 9200000000000007102, '两个成绩', '2\n100 59', 'sum=159,avg=79.50', 1.00, 2, 1, 1),
(9200000000000007205, 4, 9200000000000007103, '五个成绩降序', '5\n78 92 65 88 54', '92,88,78,65,54', 1.00, 1, 1, 1),
(9200000000000007206, 4, 9200000000000007103, '单个成绩', '1\n60', '60', 1.00, 2, 1, 1);

-- 成绩权重默认配置
DELETE FROM edu_course_grade_config WHERE course_id = 9200000000000002001;
INSERT INTO edu_course_grade_config (course_id, homework_weight, training_weight, practice_weight, update_by)
VALUES (9200000000000002001, 40.00, 40.00, 20.00, 1);

-- ============================================================================
-- 执行完毕
-- ============================================================================
