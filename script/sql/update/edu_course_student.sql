-- ----------------------------
-- 智慧教学模块 - 课程和学生表结构
-- Author: 田逸飞
-- Date: 2026-04-17
-- Note: 根据实际数据库表结构调整
-- ----------------------------

-- ----------------------------
-- 1、课程表
-- ----------------------------
DROP TABLE IF EXISTS edu_course;
CREATE TABLE edu_course (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    course_code     VARCHAR(50)  NOT NULL,
    course_name     VARCHAR(100) NOT NULL,
    course_intro    TEXT         DEFAULT NULL,
    course_category VARCHAR(50)  DEFAULT NULL,
    difficulty      TINYINT      DEFAULT 1,
    teacher_id      BIGINT       DEFAULT NULL,
    course_hour     INT          DEFAULT NULL,
    course_cover    VARCHAR(500) DEFAULT NULL,
    course_target   TEXT         DEFAULT NULL,
    course_content  MEDIUMTEXT   DEFAULT NULL,
    ai_outline      JSON         DEFAULT NULL,
    term            VARCHAR(20)  DEFAULT NULL,
    status          TINYINT      DEFAULT 0,
    create_dept     BIGINT       DEFAULT NULL,
    create_by       BIGINT       DEFAULT NULL,
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_by       BIGINT       DEFAULT NULL,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted      TINYINT(1)   NOT NULL DEFAULT 0,
    tenant_id       BIGINT       DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (course_code, tenant_id),
    KEY idx_teacher_id (teacher_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程信息表';

-- ----------------------------
-- 2、学生表
-- ----------------------------
DROP TABLE IF EXISTS edu_student;
CREATE TABLE edu_student (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    student_no   VARCHAR(50)  NOT NULL,
    name         VARCHAR(50)  NOT NULL,
    gender       TINYINT      DEFAULT NULL,
    birth_date   DATE         DEFAULT NULL,
    phone        VARCHAR(20)  DEFAULT NULL,
    email        VARCHAR(100) DEFAULT NULL,
    clazz        VARCHAR(50)  DEFAULT NULL,
    major        VARCHAR(50)  DEFAULT NULL,
    grade        VARCHAR(20)  DEFAULT NULL,
    address      VARCHAR(255) DEFAULT NULL,
    user_id      BIGINT       DEFAULT NULL,
    status       TINYINT      DEFAULT 0,
    create_dept  BIGINT       DEFAULT NULL,
    create_by    BIGINT       DEFAULT NULL,
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_by    BIGINT       DEFAULT NULL,
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted   TINYINT(1)   NOT NULL DEFAULT 0,
    tenant_id    BIGINT       DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no, tenant_id),
    KEY idx_clazz (clazz),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- ----------------------------
-- 测试数据
-- ----------------------------
INSERT INTO edu_course (id, course_code, course_name, course_intro, course_category, difficulty, teacher_id, course_hour, course_target, course_content, status, create_by) VALUES
(1, 'JAVA101', 'Java编程基础', 'Java语言入门课程，涵盖基础语法和面向对象编程', '编程语言', 1, NULL, 48, '掌握Java基础语法', 'Java基础内容...', 1, 1),
(2, 'PY201', 'Python数据分析', 'Python在数据分析领域的应用', '数据科学', 2, NULL, 32, '掌握Python数据分析技能', 'Python数据分析内容...', 1, 1);


INSERT INTO edu_student (id, student_no, name, gender, birth_date, phone, email, clazz, major, address, status, create_by) VALUES
(1, '2024001', '张三', 1, NULL, '13800138001', 'zhangsan@example.com', '计算机1班', '计算机科学', '北京市朝阳区', 0, 1),
(2, '2024002', '李四', 2, NULL, '13800138002', 'lisi@example.com', '计算机1班', '计算机科学', '上海市浦东新区', 0, 1),
(3, '2024003', '王五', 1, NULL, '13800138003', 'wangwu@example.com', '软件2班', '软件工程', '广州市天河区', 0, 1);


