-- ----------------------------
-- 智慧教学模块 - 建表 + 菜单
-- 执行此脚本即可让前端页面正常显示
-- ----------------------------

-- 1、课程表（如已存在则跳过）
CREATE TABLE IF NOT EXISTS edu_course (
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

-- 如果表已存在但缺少列，添加缺失的列（如已存在会报错，可忽略）

-- 2、学生表（如已存在则跳过）
CREATE TABLE IF NOT EXISTS edu_student (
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

-- 如果表已存在但缺少列，添加缺失的列（如已存在会报错，可忽略）

-- 3、测试数据（忽略重复）
INSERT IGNORE INTO edu_course (id, course_code, course_name, course_intro, course_category, difficulty, teacher_id, course_hour, course_target, course_content, status, create_by) VALUES
(1, 'JAVA101', 'Java编程基础', 'Java语言入门课程，涵盖基础语法和面向对象编程', '编程语言', 1, NULL, 48, '掌握Java基础语法', 'Java基础内容...', 1, 1),
(2, 'PY201', 'Python数据分析', 'Python在数据分析领域的应用', '数据科学', 2, NULL, 32, '掌握Python数据分析技能', 'Python数据分析内容...', 1, 1);


INSERT IGNORE INTO edu_student (id, student_no, name, gender, birth_date, phone, email, clazz, major, address, status, create_by) VALUES
(1, '2024001', '张三', 1, NULL, '13800138001', 'zhangsan@example.com', '计算机1班', '计算机科学', '北京市朝阳区', 0, 1),
(2, '2024002', '李四', 2, NULL, '13800138002', 'lisi@example.com', '计算机1班', '计算机科学', '上海市浦东新区', 0, 1),
(3, '2024003', '王五', 1, NULL, '13800138003', 'wangwu@example.com', '软件2班', '软件工程', '广州市天河区', 0, 1);



-- 4、菜单数据（如已存在则跳过）
-- 使用 INSERT IGNORE 避免重复插入

-- 4.1 智慧教学目录（顶级菜单）
INSERT IGNORE INTO sys_menu VALUES (1977000000000000001, '智慧教学', 0, 40, 'teaching', '', '', 1, 0, 'M', '0', '0', '', 'lucide:graduation-cap', 103, 1, NOW(), NULL, NOW(), '智慧教学目录');

-- 4.2 AI 助教
INSERT IGNORE INTO sys_menu VALUES (1977000000000000002, 'AI 助教', 1977000000000000001, 1, 'ai-assistant', 'teaching/ai-assistant/index', '', 1, 0, 'C', '0', '0', '', 'lucide:bot', 103, 1, NOW(), NULL, NOW(), 'AI助教菜单');

-- 4.3 课程管理
INSERT IGNORE INTO sys_menu VALUES (1977000000000000003, '课程管理', 1977000000000000001, 2, 'course', 'teaching/course/index', '', 1, 0, 'C', '0', '0', 'edu:course:list', 'lucide:book-open', 103, 1, NOW(), NULL, NOW(), '课程管理菜单');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000010, '课程查询', 1977000000000000003, 1, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:query', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000011, '课程新增', 1977000000000000003, 2, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:add', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000012, '课程修改', 1977000000000000003, 3, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:edit', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000013, '课程删除', 1977000000000000003, 4, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:remove', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000014, '课程导出', 1977000000000000003, 5, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:export', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000015, '生成大纲', 1977000000000000003, 6, '#', '', '', 1, 0, 'F', '0', '0', 'edu:course:generateOutline', '#', 103, 1, NOW(), NULL, NOW(), '');

-- 4.4 学生管理
INSERT IGNORE INTO sys_menu VALUES (1977000000000000004, '学生管理', 1977000000000000001, 3, 'student', 'teaching/student/index', '', 1, 0, 'C', '0', '0', 'edu:student:list', 'lucide:users', 103, 1, NOW(), NULL, NOW(), '学生管理菜单');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000020, '学生查询', 1977000000000000004, 1, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:query', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000021, '学生新增', 1977000000000000004, 2, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:add', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000022, '学生修改', 1977000000000000004, 3, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:edit', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000023, '学生删除', 1977000000000000004, 4, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:remove', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000024, '学生导出', 1977000000000000004, 5, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:export', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000025, '行为分析', 1977000000000000004, 6, '#', '', '', 1, 0, 'F', '0', '0', 'edu:student:analyze', '#', 103, 1, NOW(), NULL, NOW(), '');

-- 4.5 学习分析
INSERT IGNORE INTO sys_menu VALUES (1977000000000000005, '学习分析', 1977000000000000001, 4, 'analytics', 'teaching/analytics/index', '', 1, 0, 'C', '0', '0', '', 'lucide:bar-chart-3', 103, 1, NOW(), NULL, NOW(), '学习分析菜单');

-- 5、给admin角色(role_id=1)授权所有智慧教学菜单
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
