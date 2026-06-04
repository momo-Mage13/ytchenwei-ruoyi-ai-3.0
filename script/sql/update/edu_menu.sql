-- ----------------------------
-- 智慧教学模块 - 建表 + 菜单
-- 执行此脚本即可让前端页面正常显示
-- ----------------------------

-- 1、课程表（如已存在则跳过）
CREATE TABLE IF NOT EXISTS edu_course (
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
    create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (course_code)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='课程表';

-- 如果表已存在但缺少列，添加缺失的列（如已存在会报错，可忽略）
ALTER TABLE edu_course ADD COLUMN create_dept BIGINT DEFAULT NULL COMMENT '创建部门' AFTER status;
ALTER TABLE edu_course ADD COLUMN update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人' AFTER create_time;

-- 2、学生表（如已存在则跳过）
CREATE TABLE IF NOT EXISTS edu_student (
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
    create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学生表';

-- 如果表已存在但缺少列，添加缺失的列（如已存在会报错，可忽略）
ALTER TABLE edu_student ADD COLUMN create_dept BIGINT DEFAULT NULL COMMENT '创建部门' AFTER status;
ALTER TABLE edu_student ADD COLUMN update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人' AFTER create_time;

-- 3、测试数据（忽略重复）
INSERT IGNORE INTO edu_course VALUES (1, 'Java编程基础', 'JAVA101', 'Java语言入门课程，涵盖基础语法和面向对象编程', '编程语言', 1, '张老师', 48, NULL, '掌握Java基础语法', 'Java基础内容...', NULL, 1, 'admin', NOW(), NOW(), 0);
INSERT IGNORE INTO edu_course VALUES (2, 'Python数据分析', 'PY201', 'Python在数据分析领域的应用', '数据科学', 2, '李老师', 32, NULL, '掌握Python数据分析技能', 'Python数据分析内容...', NULL, 1, 'admin', NOW(), NOW(), 0);

INSERT IGNORE INTO edu_student VALUES (1, '2024001', '张三', 1, 20, '13800138001', 'zhangsan@example.com', '计算机1班', '计算机科学', '北京市朝阳区', 0, NOW(), NOW(), 0);
INSERT IGNORE INTO edu_student VALUES (2, '2024002', '李四', 2, 21, '13800138002', 'lisi@example.com', '计算机1班', '计算机科学', '上海市浦东新区', 0, NOW(), NOW(), 0);
INSERT IGNORE INTO edu_student VALUES (3, '2024003', '王五', 1, 22, '13800138003', 'wangwu@example.com', '软件2班', '软件工程', '广州市天河区', 0, NOW(), NOW(), 0);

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
