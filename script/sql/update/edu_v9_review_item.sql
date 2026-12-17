-- ----------------------------------------------------------------------------
-- edu_v9_review_item.sql —— 3.0 一期 A1 学习复盘记录（幂等，可重跑）
-- 1. 复盘条目表：答错题目 / 未通过用例按知识点归档，掌握后移出待补强
-- 2. 学生端菜单：学习复盘
-- 3. 权限与角色授权（学生 101 / 教师 100 / admin 1）
-- ----------------------------------------------------------------------------

-- 1. 复盘条目表
CREATE TABLE IF NOT EXISTS edu_review_item (
  id                 BIGINT       NOT NULL                COMMENT '主键',
  student_id         BIGINT       NOT NULL                COMMENT '学生用户ID（sys_user.user_id，与 edu_answer_record.user_id 同源）',
  course_id          BIGINT       NOT NULL                COMMENT '课程ID',
  source_type        VARCHAR(20)  NOT NULL                COMMENT '来源类型（question练习题/homework作业/training实训）',
  source_id          BIGINT       NOT NULL                COMMENT '来源题目/作业/实训ID',
  knowledge_point_id BIGINT                DEFAULT NULL   COMMENT '知识点ID',
  wrong_answer       VARCHAR(500)          DEFAULT NULL   COMMENT '学生错误作答',
  correct_answer     VARCHAR(500)          DEFAULT NULL   COMMENT '参考答案',
  analysis           TEXT                  DEFAULT NULL   COMMENT '解析/错误归因',
  status             TINYINT      NOT NULL DEFAULT 0      COMMENT '状态（0待补强 1已掌握）',
  mastered_time      DATETIME              DEFAULT NULL   COMMENT '掌握通过时间',
  create_dept        BIGINT                DEFAULT NULL   COMMENT '创建部门',
  create_by          BIGINT                DEFAULT NULL   COMMENT '创建者',
  create_time        DATETIME              DEFAULT NULL   COMMENT '创建时间',
  update_by          BIGINT                DEFAULT NULL   COMMENT '更新者',
  update_time        DATETIME              DEFAULT NULL   COMMENT '更新时间',
  is_deleted         TINYINT      NOT NULL DEFAULT 0      COMMENT '删除标志（0存在 2删除）',
  PRIMARY KEY (id),
  KEY idx_review_student (student_id, status),
  KEY idx_review_course (course_id),
  KEY idx_review_source (source_type, source_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习复盘条目表';

-- 2. 学生端菜单：学习复盘（挂学生工作台 1977000000000000200 下）
DELETE FROM sys_role_menu WHERE menu_id IN (1977000000000000301, 1977000000000000302, 1977000000000000303);
DELETE FROM sys_menu WHERE menu_id IN (1977000000000000301, 1977000000000000302, 1977000000000000303);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000301, '学习复盘', 1977000000000000200, 2, 'review-mine', 'edu/review-mine/index', 1, 0, 'C', '0', '0', 'education:reviewItem:list', 'ep:memo', 1, NOW());

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000302, '标记已掌握', 1977000000000000301, 1, '#', '', 1, 0, 'F', '0', '0', 'education:reviewItem:master', '#', 1, NOW());

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000303, '复盘归档', 1977000000000000301, 2, '#', '', 1, 0, 'F', '0', '0', 'education:reviewItem:add', '#', 1, NOW());

-- 3. 授权：学生角色 101 可见菜单与按钮；教师 100 与 admin 1 同步
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(101, 1977000000000000301),
(101, 1977000000000000302),
(101, 1977000000000000303);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(100, 1977000000000000301),
(1, 1977000000000000301),
(1, 1977000000000000302),
(1, 1977000000000000303);
