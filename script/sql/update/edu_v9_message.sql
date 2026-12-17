-- ----------------------------------------------------------------------------
-- edu_v9_message.sql —— 3.0 一期 G1 统一消息与学业待办（幂等，可重跑）
-- 1. 通知消息表 edu_notification
-- 2. 学业待办表 edu_todo
-- 3. 菜单：消息与待办（学生工作台 + 教学工作台各挂一个入口）
-- ----------------------------------------------------------------------------

-- 1. 通知消息表
CREATE TABLE IF NOT EXISTS edu_notification (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  receiver_id  BIGINT        NOT NULL                 COMMENT '接收人用户ID（sys_user.user_id）',
  title        VARCHAR(200)  NOT NULL                 COMMENT '标题',
  content      VARCHAR(1000)          DEFAULT NULL    COMMENT '内容',
  biz_type     VARCHAR(20)            DEFAULT NULL    COMMENT '业务类型（homework作业/system系统/review批阅）',
  biz_id       BIGINT                 DEFAULT NULL    COMMENT '业务ID',
  is_read      TINYINT       NOT NULL DEFAULT 0      COMMENT '是否已读（0未读 1已读）',
  read_time    DATETIME               DEFAULT NULL    COMMENT '阅读时间',
  create_dept  BIGINT                 DEFAULT NULL    COMMENT '创建部门',
  create_by    BIGINT                 DEFAULT NULL    COMMENT '创建者',
  create_time  DATETIME               DEFAULT NULL    COMMENT '创建时间',
  update_by    BIGINT                 DEFAULT NULL    COMMENT '更新者',
  update_time  DATETIME               DEFAULT NULL    COMMENT '更新时间',
  is_deleted   TINYINT       NOT NULL DEFAULT 0      COMMENT '删除标志（0存在 2删除）',
  PRIMARY KEY (id),
  KEY idx_notify_receiver (receiver_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知消息表';

-- 2. 学业待办表
CREATE TABLE IF NOT EXISTS edu_todo (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  user_id      BIGINT        NOT NULL                 COMMENT '用户ID（sys_user.user_id）',
  course_id    BIGINT                 DEFAULT NULL    COMMENT '课程ID',
  title        VARCHAR(200)  NOT NULL                 COMMENT '待办标题',
  biz_type     VARCHAR(20)            DEFAULT NULL    COMMENT '业务类型（homework作业/training实训/review批阅/qa答疑）',
  biz_id       BIGINT                 DEFAULT NULL    COMMENT '业务ID',
  due_time     DATETIME               DEFAULT NULL    COMMENT '截止时间',
  priority     TINYINT       NOT NULL DEFAULT 2      COMMENT '优先级（1低 2中 3高）',
  status       TINYINT       NOT NULL DEFAULT 0      COMMENT '状态（0待办 1完成）',
  sort_order   INT                    DEFAULT 0       COMMENT '排序权重',
  finish_time  DATETIME               DEFAULT NULL    COMMENT '完成时间',
  create_dept  BIGINT                 DEFAULT NULL    COMMENT '创建部门',
  create_by    BIGINT                 DEFAULT NULL    COMMENT '创建者',
  create_time  DATETIME               DEFAULT NULL    COMMENT '创建时间',
  update_by    BIGINT                 DEFAULT NULL    COMMENT '更新者',
  update_time  DATETIME               DEFAULT NULL    COMMENT '更新时间',
  is_deleted   TINYINT       NOT NULL DEFAULT 0      COMMENT '删除标志（0存在 2删除）',
  PRIMARY KEY (id),
  KEY idx_todo_user (user_id, status),
  KEY idx_todo_due (user_id, due_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学业待办表';

-- 3. 菜单：消息与待办（学生工作台 1977000000000000200 / 教学工作台 2073682829139914754）
DELETE FROM sys_role_menu WHERE menu_id IN (1977000000000000320, 1977000000000000321);
DELETE FROM sys_menu WHERE menu_id IN (1977000000000000320, 1977000000000000321);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000320, '消息与待办', 1977000000000000200, 3, 'message', 'edu/message/index', 1, 0, 'C', '0', '0', 'education:message:list', 'ep:bell', 1, NOW());

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000321, '消息与待办', 2073682829139914754, 16, 'message', 'edu/message/index', 1, 0, 'C', '0', '0', 'education:message:list', 'ep:bell', 1, NOW());

-- 4. 授权：学生 101 / 教师 100 / admin 1
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(101, 1977000000000000320),
(100, 1977000000000000321);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000320),
(1, 1977000000000000321);
