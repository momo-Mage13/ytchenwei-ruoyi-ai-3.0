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
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    course_code VARCHAR(50) NOT NULL COMMENT '课程编号（唯一）',
    course_intro TEXT COMMENT '课程简介',
    course_category VARCHAR(50) DEFAULT NULL COMMENT '课程分类',
    difficulty TINYINT DEFAULT 1 COMMENT '难度 1-初级 2-中级 3-高级',
    teacher VARCHAR(50) DEFAULT NULL COMMENT '授课教师',
    course_hour INT DEFAULT NULL COMMENT '学时',
    course_cover VARCHAR(255) DEFAULT NULL COMMENT '封面图 URL',
    course_target TEXT COMMENT '课程目标',
    course_content TEXT COMMENT '课程内容',
    ai_outline JSON COMMENT 'AI 生成的大纲',
    status TINYINT DEFAULT 0 COMMENT '状态 0-草稿 1-已发布 2-下架',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (course_code)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='课程表';

-- ----------------------------
-- 2、学生表
-- ----------------------------
DROP TABLE IF EXISTS edu_student;
CREATE TABLE edu_student (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_no VARCHAR(50) NOT NULL COMMENT '学号（唯一）',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT DEFAULT NULL COMMENT '性别',
    age INT DEFAULT NULL COMMENT '年龄',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    clazz VARCHAR(50) DEFAULT NULL COMMENT '班级',
    major VARCHAR(50) DEFAULT NULL COMMENT '专业',
    address VARCHAR(255) DEFAULT NULL COMMENT '家庭住址',
    status TINYINT DEFAULT 0 COMMENT '状态 0-正常 1-禁用 2-毕业',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学生表';

-- ----------------------------
-- 测试数据
-- ----------------------------
INSERT INTO edu_course VALUES (1, 'Java编程基础', 'JAVA101', 'Java语言入门课程，涵盖基础语法和面向对象编程', '编程语言', 1, '张老师', 48, NULL, '掌握Java基础语法', 'Java基础内容...', NULL, 1, 'admin', NOW(), NOW(), 0);
INSERT INTO edu_course VALUES (2, 'Python数据分析', 'PY201', 'Python在数据分析领域的应用', '数据科学', 2, '李老师', 32, NULL, '掌握Python数据分析技能', 'Python数据分析内容...', NULL, 1, 'admin', NOW(), NOW(), 0);

INSERT INTO edu_student VALUES (1, '2024001', '张三', 1, 20, '13800138001', 'zhangsan@example.com', '计算机1班', '计算机科学', '北京市朝阳区', 0, NOW(), NOW(), 0);
INSERT INTO edu_student VALUES (2, '2024002', '李四', 2, 21, '13800138002', 'lisi@example.com', '计算机1班', '计算机科学', '上海市浦东新区', 0, NOW(), NOW(), 0);
INSERT INTO edu_student VALUES (3, '2024003', '王五', 1, 22, '13800138003', 'wangwu@example.com', '软件2班', '软件工程', '广州市天河区', 0, NOW(), NOW(), 0);
