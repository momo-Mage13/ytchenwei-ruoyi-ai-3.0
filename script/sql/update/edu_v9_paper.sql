-- ----------------------------------------------------------------------------
-- edu_v9_paper.sql —— 3.0 二期 D2 组卷与任务编排（幂等，可重跑）
-- 1. edu_paper 试卷/任务模板
-- 2. edu_paper_question 试卷题目关联
-- 3. 菜单与权限（教师组卷/发布，学生端经待办/任务入口进入）
-- ----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS edu_paper (
  id              BIGINT        NOT NULL                 COMMENT '主键',
  course_id       BIGINT        NOT NULL                 COMMENT '课程ID',
  teacher_id      BIGINT        NOT NULL                 COMMENT '教师ID',
  title           VARCHAR(200)  NOT NULL                 COMMENT '试卷/任务标题',
  paper_type      VARCHAR(20)   NOT NULL DEFAULT 'task'  COMMENT '类型（exam试卷 task任务）',
  knowledge_scope VARCHAR(500)           DEFAULT NULL    COMMENT '知识点范围',
  difficulty      TINYINT                DEFAULT 3       COMMENT '难度1-5',
  status          TINYINT       NOT NULL DEFAULT 0      COMMENT '状态（0草稿 1已保存 2已发布）',
  deadline        DATETIME               DEFAULT NULL    COMMENT '截止时间',
  total_score     DECIMAL(6,2)           DEFAULT 0       COMMENT '总分',
  create_dept     BIGINT                 DEFAULT NULL    COMMENT '创建部门',
  create_by       BIGINT                 DEFAULT NULL    COMMENT '创建者',
  create_time     DATETIME               DEFAULT NULL    COMMENT '创建时间',
  update_by       BIGINT                 DEFAULT NULL    COMMENT '更新者',
  update_time     DATETIME               DEFAULT NULL    COMMENT '更新时间',
  is_deleted      TINYINT       NOT NULL DEFAULT 0      COMMENT '删除标志（0存在 2删除）',
  PRIMARY KEY (id),
  KEY idx_paper_course (course_id, paper_type, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组卷与任务模板';

CREATE TABLE IF NOT EXISTS edu_paper_question (
  id          BIGINT        NOT NULL                 COMMENT '主键',
  paper_id    BIGINT        NOT NULL                 COMMENT '试卷ID',
  question_id BIGINT        NOT NULL                 COMMENT '题目ID（edu_question.id）',
  sort_order  INT           NOT NULL DEFAULT 0       COMMENT '序号',
  score       DECIMAL(5,2)           DEFAULT 5       COMMENT '分值',
  PRIMARY KEY (id),
  UNIQUE KEY uk_paper_question (paper_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷题目关联';

-- 菜单
DELETE FROM sys_role_menu WHERE menu_id IN (1977000000000000390, 1977000000000000391, 1977000000000000392);
DELETE FROM sys_menu WHERE menu_id IN (1977000000000000390, 1977000000000000391, 1977000000000000392);

-- 教师端：组卷与任务
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000390, '组卷与任务', 2073682829139914754, 21, 'paper', 'edu/paper/index', 1, 0, 'C', '0', '0', 'education:paper:list', 'ep:tickets', 1, NOW());

-- 教师端按钮：发布
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000391, '发布试卷', 1977000000000000390, 1, '#', '', 1, 0, 'F', '0', '0', 'education:paper:publish', '#', 1, NOW());

-- 学生端：我的任务
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000392, '我的任务', 1977000000000000200, 8, 'paper', 'edu/paper-mine/index', 1, 0, 'C', '0', '0', 'education:paper:list', 'ep:list', 1, NOW());

-- 授权
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100, 1977000000000000390),
(100, 1977000000000000391),
(101, 1977000000000000392);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000390),
(1, 1977000000000000391),
(1, 1977000000000000392);
