-- ----------------------------------------------------------------------------
-- edu_v9_discuss_ai.sql —— 3.0 二期 C3 课程研讨与互助答疑 + F1/F2/F3 AI 学术辅助（幂等）
-- 1. edu_topic 议题/提问
-- 2. edu_topic_reply 回复/答疑（含 AI 回复）
-- 3. edu_ai_suggestion AI 建议记录
-- 4. 菜单与权限
-- ----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS edu_topic (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  course_id    BIGINT        NOT NULL                 COMMENT '课程ID',
  student_id   BIGINT        NOT NULL                 COMMENT '发起人ID',
  title        VARCHAR(200)  NOT NULL                 COMMENT '议题标题',
  content      TEXT                   DEFAULT NULL    COMMENT '详细内容',
  anonymous    TINYINT       NOT NULL DEFAULT 0      COMMENT '是否匿名（0否 1是）',
  status       TINYINT       NOT NULL DEFAULT 0      COMMENT '状态（0开放 1已采纳 2已关闭）',
  reply_count  INT           NOT NULL DEFAULT 0      COMMENT '回复数',
  create_dept  BIGINT                 DEFAULT NULL    COMMENT '创建部门',
  create_by    BIGINT                 DEFAULT NULL    COMMENT '创建者',
  create_time  DATETIME               DEFAULT NULL    COMMENT '创建时间',
  update_by    BIGINT                 DEFAULT NULL    COMMENT '更新者',
  update_time  DATETIME               DEFAULT NULL    COMMENT '更新时间',
  is_deleted   TINYINT       NOT NULL DEFAULT 0      COMMENT '删除标志（0存在 2删除）',
  PRIMARY KEY (id),
  KEY idx_topic_course (course_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程研讨议题';

CREATE TABLE IF NOT EXISTS edu_topic_reply (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  topic_id     BIGINT        NOT NULL                 COMMENT '议题ID',
  replier_id   BIGINT        NOT NULL DEFAULT 0      COMMENT '回复人ID（AI为0）',
  replier_role VARCHAR(20)   NOT NULL DEFAULT 'student' COMMENT '回复人角色（student/teacher/ai）',
  content      TEXT          NOT NULL                 COMMENT '回复内容',
  is_adopted   TINYINT       NOT NULL DEFAULT 0      COMMENT '是否被采纳为优质解答',
  create_time  DATETIME               DEFAULT NULL    COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_reply_topic (topic_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='议题回复';

CREATE TABLE IF NOT EXISTS edu_ai_suggestion (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  user_id      BIGINT        NOT NULL                 COMMENT '用户ID',
  role         VARCHAR(20)   NOT NULL                 COMMENT '角色（student/teacher）',
  course_id    BIGINT                 DEFAULT NULL    COMMENT '课程ID',
  type         VARCHAR(20)   NOT NULL                 COMMENT '类型（explain讲解/suggest建议/socratic研讨）',
  biz_id       BIGINT                 DEFAULT NULL    COMMENT '关联业务ID（如复盘项ID）',
  question     TEXT                   DEFAULT NULL    COMMENT '用户提问',
  answer       TEXT          NOT NULL                 COMMENT 'AI回复',
  create_time  DATETIME               DEFAULT NULL    COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_ai_user (user_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI建议记录';

-- 菜单
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 1977000000000000400 AND 1977000000000000410;
DELETE FROM sys_menu WHERE menu_id BETWEEN 1977000000000000400 AND 1977000000000000410;

-- 学生端
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time) VALUES
(1977000000000000400, '研讨答疑', 1977000000000000200, 9, 'discuss', 'edu/discuss/index', 1, 0, 'C', '0', '0', 'education:topic:list', 'ep:chat-dot-square', 1, NOW()),
(1977000000000000402, '启发式研讨', 1977000000000000200, 10, 'ai-chat', 'edu/ai-chat/index', 1, 0, 'C', '0', '0', 'education:ai:socratic', 'ep:comment', 1, NOW()),
(1977000000000000403, '问题归因', 1977000000000000200, 11, 'ai-explain', 'edu/ai-explain/index', 1, 0, 'C', '0', '0', 'education:ai:explain', 'ep:search', 1, NOW()),
(1977000000000000404, '学习建议', 1977000000000000200, 12, 'ai-suggest', 'edu/ai-suggest/index', 1, 0, 'C', '0', '0', 'education:ai:suggest', 'ep:magic-stick', 1, NOW());

-- 教师端
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time) VALUES
(1977000000000000401, '研讨答疑', 2073682829139914754, 22, 'discuss', 'edu/discuss/index', 1, 0, 'C', '0', '0', 'education:topic:list', 'ep:chat-dot-square', 1, NOW()),
(1977000000000000405, '教学建议', 2073682829139914754, 23, 'ai-suggest', 'edu/ai-suggest/index', 1, 0, 'C', '0', '0', 'education:ai:suggest', 'ep:magic-stick', 1, NOW());

-- 按钮（议题：发起 / 回复 / 采纳与关闭 / 删除）
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time) VALUES
(1977000000000000406, '发起议题', 1977000000000000400, 1, '#', '', 1, 0, 'F', '0', '0', 'education:topic:add', '#', 1, NOW()),
(1977000000000000407, '回复议题', 1977000000000000400, 2, '#', '', 1, 0, 'F', '0', '0', 'education:topic:reply', '#', 1, NOW()),
(1977000000000000408, '采纳或关闭', 1977000000000000401, 1, '#', '', 1, 0, 'F', '0', '0', 'education:topic:adopt', '#', 1, NOW()),
(1977000000000000409, '删除议题', 1977000000000000400, 3, '#', '', 1, 0, 'F', '0', '0', 'education:topic:remove', '#', 1, NOW()),
(1977000000000000410, '回复议题', 1977000000000000401, 2, '#', '', 1, 0, 'F', '0', '0', 'education:topic:reply', '#', 1, NOW());

-- 授权
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100, 1977000000000000401),
(100, 1977000000000000405),
(100, 1977000000000000408),
(100, 1977000000000000410),
(101, 1977000000000000400),
(101, 1977000000000000402),
(101, 1977000000000000403),
(101, 1977000000000000404),
(101, 1977000000000000406),
(101, 1977000000000000407),
(101, 1977000000000000409);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000400),
(1, 1977000000000000401),
(1, 1977000000000000402),
(1, 1977000000000000403),
(1, 1977000000000000404),
(1, 1977000000000000405),
(1, 1977000000000000406),
(1, 1977000000000000407),
(1, 1977000000000000408),
(1, 1977000000000000409),
(1, 1977000000000000410);
