-- ----------------------------------------------------------------------------
-- edu_v9_quiz.sql —— 3.0 二期 B2/B5 随堂测验（幂等，可重跑）
-- 1. edu_quiz 测验主表
-- 2. edu_quiz_question 测验题目关联
-- 3. edu_quiz_answer 学生作答
-- 4. 菜单与权限（教师发布统计 / 学生作答）
-- ----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS edu_quiz (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  course_id    BIGINT        NOT NULL                 COMMENT '课程ID',
  title        VARCHAR(200)  NOT NULL                 COMMENT '测验标题',
  description  VARCHAR(500)           DEFAULT NULL    COMMENT '说明',
  status       TINYINT       NOT NULL DEFAULT 0      COMMENT '状态（0草稿 1已发布 2已结束）',
  duration     INT                    DEFAULT 10      COMMENT '建议作答时长（分钟）',
  start_time   DATETIME               DEFAULT NULL    COMMENT '开始时间',
  end_time     DATETIME               DEFAULT NULL    COMMENT '结束时间',
  create_dept  BIGINT                 DEFAULT NULL    COMMENT '创建部门',
  create_by    BIGINT                 DEFAULT NULL    COMMENT '创建者',
  create_time  DATETIME               DEFAULT NULL    COMMENT '创建时间',
  update_by    BIGINT                 DEFAULT NULL    COMMENT '更新者',
  update_time  DATETIME               DEFAULT NULL    COMMENT '更新时间',
  is_deleted   TINYINT       NOT NULL DEFAULT 0      COMMENT '删除标志（0存在 2删除）',
  PRIMARY KEY (id),
  KEY idx_quiz_course (course_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='随堂测验';

CREATE TABLE IF NOT EXISTS edu_quiz_question (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  quiz_id      BIGINT        NOT NULL                 COMMENT '测验ID',
  question_id  BIGINT        NOT NULL                 COMMENT '题目ID（edu_question.id）',
  sort         INT           NOT NULL DEFAULT 0       COMMENT '排序',
  PRIMARY KEY (id),
  UNIQUE KEY uk_quiz_question (quiz_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='随堂测验题目';

CREATE TABLE IF NOT EXISTS edu_quiz_answer (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  quiz_id      BIGINT        NOT NULL                 COMMENT '测验ID',
  question_id  BIGINT        NOT NULL                 COMMENT '题目ID',
  user_id      BIGINT        NOT NULL                 COMMENT '学生用户ID',
  answer       VARCHAR(500)           DEFAULT NULL    COMMENT '学生作答',
  is_correct   TINYINT                DEFAULT NULL    COMMENT '是否正确（0否 1是）',
  submit_time  DATETIME               DEFAULT NULL    COMMENT '提交时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_quiz_answer (quiz_id, question_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='随堂测验作答';

-- 菜单
DELETE FROM sys_role_menu WHERE menu_id IN (1977000000000000380, 1977000000000000381, 1977000000000000382);
DELETE FROM sys_menu WHERE menu_id IN (1977000000000000380, 1977000000000000381, 1977000000000000382);

-- 教师端：随堂测验
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000380, '随堂测验', 2073682829139914754, 20, 'quiz', 'edu/quiz/index', 1, 0, 'C', '0', '0', 'education:quiz:list', 'ep:document-checked', 1, NOW());

-- 教师端按钮：发布
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000382, '发布测验', 1977000000000000380, 1, '#', '', 1, 0, 'F', '0', '0', 'education:quiz:publish', '#', 1, NOW());

-- 学生端：随堂测验
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000381, '随堂测验', 1977000000000000200, 7, 'quiz', 'edu/quiz-mine/index', 1, 0, 'C', '0', '0', 'education:quiz:answer', 'ep:edit', 1, NOW());

-- 授权
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100, 1977000000000000380),
(100, 1977000000000000382),
(101, 1977000000000000381);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000380),
(1, 1977000000000000382),
(1, 1977000000000000381);
