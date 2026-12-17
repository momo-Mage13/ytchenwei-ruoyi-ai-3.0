-- ----------------------------
-- 智慧教学模块 - 全新初始化（删除旧表重建）
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 0;

-- 删除旧表
DROP TABLE IF EXISTS edu_learning_path;
DROP TABLE IF EXISTS edu_student_course;
DROP TABLE IF EXISTS edu_student;
DROP TABLE IF EXISTS edu_course;

SET FOREIGN_KEY_CHECKS = 1;

-- 1、课程表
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

-- 2、学生表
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

-- 3、学习路径表
CREATE TABLE edu_learning_path (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT DEFAULT NULL,
    path_name VARCHAR(200) NOT NULL,
    path_data LONGTEXT,
    current_step INT DEFAULT 0,
    total_steps INT DEFAULT 0,
    progress DECIMAL(5,2) DEFAULT 0.00,
    ai_generated TINYINT DEFAULT 1,
    status CHAR(1) DEFAULT '0',
    start_time DATETIME DEFAULT NULL,
    complete_time DATETIME DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_dept BIGINT DEFAULT NULL,
    create_by BIGINT DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    tenant_id BIGINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_student_id (student_id),
    KEY idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习路径表';

-- 4、课程测试数据（create_by 是用户ID，数字类型）
INSERT INTO edu_course (id, course_code, course_name, course_intro, course_category, difficulty, teacher_id, course_hour, course_target, course_content, status, create_by) VALUES
(1, 'JAVA101', 'Java编程基础', 'Java语言入门课程，涵盖基础语法和面向对象编程', '编程语言', 1, NULL, 48, '掌握Java基础语法', 'Java基础内容...', 1, 1),
(2, 'PY201', 'Python数据分析', 'Python在数据分析领域的应用', '数据科学', 2, NULL, 32, '掌握Python数据分析技能', 'Python数据分析内容...', 1, 1),
(3, 'WEB301', 'Web前端开发', 'HTML/CSS/JavaScript/Vue前端开发', '前端技术', 1, NULL, 64, '掌握Web前端开发技能', 'Web前端开发内容...', 1, 1);

-- 5、学生测试数据
INSERT INTO edu_student (id, student_no, name, gender, birth_date, phone, email, clazz, major, address, status, create_by) VALUES
(1, '2024001', '张三', 1, NULL, '13800138001', 'zhangsan@example.com', '计算机1班', '计算机科学', '北京市朝阳区', 0, 1),
(2, '2024002', '李四', 2, NULL, '13800138002', 'lisi@example.com', '计算机1班', '计算机科学', '上海市浦东新区', 0, 1),
(3, '2024003', '王五', 1, NULL, '13800138003', 'wangwu@example.com', '软件2班', '软件工程', '广州市天河区', 0, 1);

-- 6、学习路径测试数据
INSERT INTO edu_learning_path (id, student_id, course_id, path_name, path_data, current_step, total_steps, progress, ai_generated, status, create_by) VALUES
(1, 1, 1, 'Java开发学习路径', '{"steps":[{"name":"Java基础","completed":true},{"name":"面向对象","completed":true},{"name":"集合框架","completed":false}]}', 2, 10, 20.00, 1, '0', 1),
(2, 2, 2, 'Python数据分析路径', '{"steps":[{"name":"Python基础","completed":true},{"name":"NumPy","completed":true},{"name":"Pandas","completed":false}]}', 5, 8, 62.50, 1, '0', 1),
(3, 3, 3, 'Web前端开发路径', '{"steps":[{"name":"HTML/CSS","completed":true},{"name":"JavaScript","completed":true},{"name":"Vue.js","completed":true}]}', 10, 10, 100.00, 0, '1', 1);

-- 7、菜单数据（INSERT IGNORE 防止重复）

-- 智慧教学目录
INSERT IGNORE INTO sys_menu VALUES (1977000000000000001, '智慧教学', 0, 40, 'teaching', '', '', 1, 0, 'M', '0', '0', '', 'lucide:graduation-cap', 103, 1, NOW(), NULL, NOW(), '智慧教学目录');

-- AI助教
INSERT IGNORE INTO sys_menu VALUES (1977000000000000002, 'AI 助教', 1977000000000000001, 1, 'ai-assistant', 'teaching/ai-assistant/index', '', 1, 0, 'C', '0', '0', '', 'lucide:bot', 103, 1, NOW(), NULL, NOW(), '');

-- 课程管理
INSERT IGNORE INTO sys_menu VALUES (1977000000000000003, '课程管理', 1977000000000000001, 2, 'course', 'teaching/course/index', '', 1, 0, 'C', '0', '0', 'edu:course:list', 'lucide:book-open', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000010, '课程查询', 1977000000000000003, 1, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:query', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000011, '课程新增', 1977000000000000003, 2, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:add', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000012, '课程修改', 1977000000000000003, 3, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:edit', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000013, '课程删除', 1977000000000000003, 4, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:remove', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000014, '课程导出', 1977000000000000003, 5, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:export', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000015, '生成大纲', 1977000000000000003, 6, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:generateOutline', '#', 103, 1, NOW(), NULL, NOW(), '');

-- 学生管理
INSERT IGNORE INTO sys_menu VALUES (1977000000000000004, '学生管理', 1977000000000000001, 3, 'student', 'teaching/student/index', '', 1, 0, 'C', '0', '0', 'edu:student:list', 'lucide:users', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000020, '学生查询', 1977000000000000004, 1, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:query', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000021, '学生新增', 1977000000000000004, 2, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:add', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000022, '学生修改', 1977000000000000004, 3, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:edit', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000023, '学生删除', 1977000000000000004, 4, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:remove', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000024, '学生导出', 1977000000000000004, 5, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:export', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000025, '行为分析', 1977000000000000004, 6, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:analyze', '#', 103, 1, NOW(), NULL, NOW(), '');

-- 学习分析
INSERT IGNORE INTO sys_menu VALUES (1977000000000000005, '学习分析', 1977000000000000001, 4, 'analytics', 'teaching/analytics/index', '', 1, 0, 'C', '0', '0', '', 'lucide:bar-chart-3', 103, 1, NOW(), NULL, NOW(), '');

-- 学习路径管理
INSERT IGNORE INTO sys_menu VALUES (1977000000000000030, '学习路径管理', 1977000000000000001, 5, 'learning-path', 'teaching/learningPath/index', '', 1, 0, 'C', '0', '0', 'education:learningPath:list', 'lucide:route', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000031, '路径查询', 1977000000000000030, 1, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:query', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000032, '路径新增', 1977000000000000030, 2, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:add', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000033, '路径修改', 1977000000000000030, 3, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:edit', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000034, '路径删除', 1977000000000000030, 4, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:remove', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000035, 'AI生成路径', 1977000000000000030, 5, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:generate', '#', 103, 1, NOW(), NULL, NOW(), '');

-- AI评估报告
INSERT IGNORE INTO sys_menu VALUES (1977000000000000040, 'AI评估报告', 1977000000000000001, 6, 'assessment', 'teaching/assessment/index', '', 1, 0, 'C', '0', '0', 'education:assessment:generate', 'lucide:clipboard-check', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000041, '能力分析', 1977000000000000040, 1, '#', '', '', 1, 0, 'F', '0', '0', 'education:assessment:analyze', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000042, '作业批改', 1977000000000000040, 2, '#', '', '', 1, 0, 'F', '0', '0', 'education:assessment:grade', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000043, '学习建议', 1977000000000000040, 3, '#', '', '', 1, 0, 'F', '0', '0', 'education:assessment:suggestions', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000044, '雷达图', 1977000000000000040, 4, '#', '', '', 1, 0, 'F', '0', '0', 'education:assessment:radar', '#', 103, 1, NOW(), NULL, NOW(), '');

-- 实时聊天室
INSERT IGNORE INTO sys_menu VALUES (1977000000000000050, '实时聊天室', 1977000000000000001, 7, 'chat', 'teaching/chat/index', '', 1, 0, 'C', '0', '0', '', 'lucide:message-circle', 103, 1, NOW(), NULL, NOW(), '');

-- 智能推荐系统
INSERT IGNORE INTO sys_menu VALUES (1977000000000000060, '智能推荐系统', 1977000000000000001, 8, 'recommendation', 'teaching/recommendation/index', '', 1, 0, 'C', '0', '0', 'education:recommendation:path', 'lucide:sparkles', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000061, '学习模式', 1977000000000000060, 1, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:pattern', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000062, '课程推荐', 1977000000000000060, 2, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:courses', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000063, '掌握度分析', 1977000000000000060, 3, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:mastery', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000064, '效果预测', 1977000000000000060, 4, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:predict', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000065, '学习仪表盘', 1977000000000000060, 5, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:dashboard', '#', 103, 1, NOW(), NULL, NOW(), '');

-- AI智能问答
INSERT IGNORE INTO sys_menu VALUES (1977000000000000070, 'AI智能问答', 1977000000000000001, 9, 'qa', 'teaching/qa/index', '', 1, 0, 'C', '0', '0', '', 'lucide:messages-square', 103, 1, NOW(), NULL, NOW(), '');

-- 知识库管理
INSERT IGNORE INTO sys_menu VALUES (1977000000000000080, '知识库管理', 1977000000000000001, 10, 'knowledge-base', 'teaching/knowledge-base/index', '', 1, 0, 'C', '0', '0', '', 'lucide:library', 103, 1, NOW(), NULL, NOW(), '');

-- 8、授权admin角色
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000001);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000002);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000003);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000004);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000005);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000010);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000011);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000012);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000013);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000014);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000015);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000020);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000021);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000022);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000023);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000024);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000025);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000030);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000031);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000032);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000033);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000034);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000035);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000040);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000041);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000042);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000043);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000044);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000050);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000060);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000061);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000062);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000063);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000064);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000065);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000070);
INSERT IGNORE INTO sys_role_menu VALUES (1, 1977000000000000080);
