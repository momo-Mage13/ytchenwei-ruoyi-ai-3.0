-- ----------------------------
-- 智慧教学新功能 - 学习路径/AI评估/实时聊天/智能推荐
-- 执行此脚本创建表和菜单
-- ----------------------------

-- 1、学习路径表
CREATE TABLE IF NOT EXISTS edu_learning_path (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    course_id BIGINT DEFAULT NULL COMMENT '课程ID',
    path_name VARCHAR(200) NOT NULL COMMENT '学习路径名称',
    path_data LONGTEXT COMMENT '学习路径数据(JSON格式)',
    current_step INT DEFAULT 0 COMMENT '当前学习步骤',
    total_steps INT DEFAULT 0 COMMENT '总步骤数',
    progress DECIMAL(5,2) DEFAULT 0.00 COMMENT '学习进度(百分比)',
    ai_generated TINYINT DEFAULT 1 COMMENT '是否AI生成(0否 1是)',
    status CHAR(1) DEFAULT '0' COMMENT '状态(0进行中 1已完成 2已暂停)',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    complete_time DATETIME DEFAULT NULL COMMENT '完成时间',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_dept BIGINT DEFAULT NULL COMMENT '创建部门',
    create_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    PRIMARY KEY (id),
    KEY idx_student_id (student_id),
    KEY idx_course_id (course_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学习路径表';

-- 2、测试数据
INSERT IGNORE INTO edu_learning_path (id, student_id, course_id, path_name, path_data, current_step, total_steps, progress, ai_generated, status, create_by, create_time, update_time) VALUES
(1, 1, 1, 'Java开发学习路径', '{"steps":[{"name":"Java基础","completed":true},{"name":"面向对象","completed":true},{"name":"集合框架","completed":true},{"name":"多线程","completed":false},{"name":"网络编程","completed":false}]}', 3, 10, 30.00, 1, '0', 'admin', NOW(), NOW()),
(2, 2, 2, 'Python数据分析路径', '{"steps":[{"name":"Python基础","completed":true},{"name":"NumPy","completed":true},{"name":"Pandas","completed":true},{"name":"Matplotlib","completed":true}]}', 7, 8, 87.50, 1, '0', 'admin', NOW(), NOW()),
(3, 3, 1, 'Web前端开发路径', '{"steps":[{"name":"HTML/CSS","completed":true},{"name":"JavaScript","completed":true},{"name":"Vue.js","completed":true}]}', 10, 10, 100.00, 0, '1', 'admin', NOW(), NOW());

-- 3、菜单数据 - 新功能菜单

-- 3.1 学习路径管理
INSERT IGNORE INTO sys_menu VALUES (1977000000000000030, '学习路径管理', 1977000000000000001, 5, 'learning-path', 'teaching/learningPath/index', '', 1, 0, 'C', '0', '0', 'education:learningPath:list', 'lucide:route', 103, 1, NOW(), NULL, NOW(), '学习路径管理菜单');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000031, '学习路径查询', 1977000000000000030, 1, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:query', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000032, '学习路径新增', 1977000000000000030, 2, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:add', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000033, '学习路径修改', 1977000000000000030, 3, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:edit', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000034, '学习路径删除', 1977000000000000030, 4, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:remove', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000035, 'AI生成路径', 1977000000000000030, 5, '#', '', '', 1, 0, 'F', '0', '0', 'education:learningPath:generate', '#', 103, 1, NOW(), NULL, NOW(), '');

-- 3.2 AI评估报告
INSERT IGNORE INTO sys_menu VALUES (1977000000000000040, 'AI评估报告', 1977000000000000001, 6, 'assessment', 'teaching/assessment/index', '', 1, 0, 'C', '0', '0', 'education:assessment:generate', 'lucide:clipboard-check', 103, 1, NOW(), NULL, NOW(), 'AI评估报告菜单');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000041, '能力分析', 1977000000000000040, 1, '#', '', '', 1, 0, 'F', '0', '0', 'education:assessment:analyze', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000042, '作业批改', 1977000000000000040, 2, '#', '', '', 1, 0, 'F', '0', '0', 'education:assessment:grade', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000043, '学习建议', 1977000000000000040, 3, '#', '', '', 1, 0, 'F', '0', '0', 'education:assessment:suggestions', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000044, '雷达图数据', 1977000000000000040, 4, '#', '', '', 1, 0, 'F', '0', '0', 'education:assessment:radar', '#', 103, 1, NOW(), NULL, NOW(), '');

-- 3.3 实时聊天室
INSERT IGNORE INTO sys_menu VALUES (1977000000000000050, '实时聊天室', 1977000000000000001, 7, 'chat', 'teaching/chat/index', '', 1, 0, 'C', '0', '0', '', 'lucide:message-circle', 103, 1, NOW(), NULL, NOW(), '实时聊天室菜单');

-- 3.4 智能推荐系统
INSERT IGNORE INTO sys_menu VALUES (1977000000000000060, '智能推荐系统', 1977000000000000001, 8, 'recommendation', 'teaching/recommendation/index', '', 1, 0, 'C', '0', '0', 'education:recommendation:path', 'lucide:sparkles', 103, 1, NOW(), NULL, NOW(), '智能推荐系统菜单');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000061, '学习模式分析', 1977000000000000060, 1, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:pattern', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000062, '课程推荐', 1977000000000000060, 2, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:courses', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000063, '知识点掌握度', 1977000000000000060, 3, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:mastery', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000064, '学习效果预测', 1977000000000000060, 4, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:predict', '#', 103, 1, NOW(), NULL, NOW(), '');
INSERT IGNORE INTO sys_menu VALUES (1977000000000000065, '学习仪表盘', 1977000000000000060, 5, '#', '', '', 1, 0, 'F', '0', '0', 'education:recommendation:dashboard', '#', 103, 1, NOW(), NULL, NOW(), '');

-- 3.5 AI问答(QA)
INSERT IGNORE INTO sys_menu VALUES (1977000000000000070, 'AI智能问答', 1977000000000000001, 9, 'qa', 'teaching/qa/index', '', 1, 0, 'C', '0', '0', '', 'lucide:messages-square', 103, 1, NOW(), NULL, NOW(), 'AI智能问答菜单');

-- 3.6 知识库管理
INSERT IGNORE INTO sys_menu VALUES (1977000000000000080, '知识库管理', 1977000000000000001, 10, 'knowledge-base', 'teaching/knowledge-base/index', '', 1, 0, 'C', '0', '0', '', 'lucide:library', 103, 1, NOW(), NULL, NOW(), '知识库管理菜单');

-- 4、给admin角色授权所有新菜单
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
