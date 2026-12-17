-- ----------------------------------------------------------------------------
-- edu_v9_p2.sql —— 3.0 二期 P2：A4 学习计划 / C1-C2-C4 项目实践 / E1-E2 学业指导（幂等）
-- ----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS edu_study_plan (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  student_id   BIGINT        NOT NULL                 COMMENT '学生ID',
  course_id    BIGINT                 DEFAULT NULL    COMMENT '课程ID（可空）',
  title        VARCHAR(200)  NOT NULL                 COMMENT '计划标题',
  target_desc  VARCHAR(1000)          DEFAULT NULL    COMMENT '目标说明',
  plan_start   DATE                   DEFAULT NULL    COMMENT '开始日',
  plan_end     DATE                   DEFAULT NULL    COMMENT '截止日',
  status       TINYINT       NOT NULL DEFAULT 0      COMMENT '0进行中 1已完成 2已搁置',
  create_dept  BIGINT                 DEFAULT NULL    COMMENT '创建部门',
  create_by    BIGINT                 DEFAULT NULL    COMMENT '创建者',
  create_time  DATETIME               DEFAULT NULL    COMMENT '创建时间',
  update_by    BIGINT                 DEFAULT NULL    COMMENT '更新者',
  update_time  DATETIME               DEFAULT NULL    COMMENT '更新时间',
  is_deleted   TINYINT       NOT NULL DEFAULT 0      COMMENT '删除标志',
  PRIMARY KEY (id),
  KEY idx_plan_student (student_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自主学习计划';

CREATE TABLE IF NOT EXISTS edu_plan_review (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  plan_id      BIGINT        NOT NULL                 COMMENT '计划ID',
  student_id   BIGINT        NOT NULL                 COMMENT '学生ID',
  course_id    BIGINT                 DEFAULT NULL    COMMENT '课程ID',
  period_label VARCHAR(50)           DEFAULT NULL    COMMENT '阶段标签',
  summary      TEXT                   DEFAULT NULL    COMMENT '阶段总结',
  achievement  TEXT                   DEFAULT NULL    COMMENT '完成情况',
  next_focus   VARCHAR(1000)          DEFAULT NULL    COMMENT '下一阶段重点',
  review_time  DATETIME               DEFAULT NULL    COMMENT '复盘时间',
  PRIMARY KEY (id),
  KEY idx_plan_review (plan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='阶段复盘记录';

CREATE TABLE IF NOT EXISTS edu_project (
  id           BIGINT        NOT NULL                 COMMENT '主键',
  course_id    BIGINT        NOT NULL                 COMMENT '课程ID',
  teacher_id   BIGINT        NOT NULL                 COMMENT '指导教师ID',
  name         VARCHAR(200)  NOT NULL                 COMMENT '项目名称',
  description  TEXT                   DEFAULT NULL    COMMENT '项目说明',
  requirement  TEXT                   DEFAULT NULL    COMMENT '任务要求',
  start_time   DATETIME               DEFAULT NULL    COMMENT '开始时间',
  deadline     DATETIME               DEFAULT NULL    COMMENT '截止时间',
  status       TINYINT       NOT NULL DEFAULT 0      COMMENT '0招募 1进行中 2已结项',
  create_dept  BIGINT                 DEFAULT NULL    COMMENT '创建部门',
  create_by    BIGINT                 DEFAULT NULL    COMMENT '创建者',
  create_time  DATETIME               DEFAULT NULL    COMMENT '创建时间',
  update_by    BIGINT                 DEFAULT NULL    COMMENT '更新者',
  update_time  DATETIME               DEFAULT NULL    COMMENT '更新时间',
  is_deleted   TINYINT       NOT NULL DEFAULT 0      COMMENT '删除标志',
  PRIMARY KEY (id),
  KEY idx_project_course (course_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程项目';

CREATE TABLE IF NOT EXISTS edu_project_member (
  id                 BIGINT        NOT NULL             COMMENT '主键',
  project_id         BIGINT        NOT NULL             COMMENT '项目ID',
  student_id         BIGINT        NOT NULL             COMMENT '学生ID',
  role               VARCHAR(20)   NOT NULL DEFAULT 'member' COMMENT 'leader/member',
  contribution_desc  VARCHAR(500)           DEFAULT NULL COMMENT '分工与贡献说明',
  join_time          DATETIME               DEFAULT NULL COMMENT '加入时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_project_member (project_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目成员';

CREATE TABLE IF NOT EXISTS edu_deliverable (
  id               BIGINT        NOT NULL                 COMMENT '主键',
  project_id       BIGINT        NOT NULL                 COMMENT '项目ID',
  student_id       BIGINT        NOT NULL                 COMMENT '上传学生ID',
  title            VARCHAR(200)  NOT NULL                 COMMENT '成果标题',
  deliverable_type VARCHAR(20)   NOT NULL DEFAULT 'work'  COMMENT 'work/report/code',
  attachment_id    BIGINT                 DEFAULT NULL    COMMENT '附件ID',
  description      VARCHAR(1000)          DEFAULT NULL    COMMENT '成果说明',
  visibility       TINYINT       NOT NULL DEFAULT 0      COMMENT '0课程内 1公开作品集',
  create_time      DATETIME               DEFAULT NULL    COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_deliverable_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目成果';

CREATE TABLE IF NOT EXISTS edu_peer_review (
  id             BIGINT        NOT NULL                 COMMENT '主键',
  project_id     BIGINT        NOT NULL                 COMMENT '项目ID',
  reviewer_id    BIGINT        NOT NULL                 COMMENT '评审人ID',
  reviewee_id    BIGINT        NOT NULL                 COMMENT '被评审人ID',
  deliverable_id BIGINT                 DEFAULT NULL    COMMENT '被评审成果ID',
  overall_score  DECIMAL(5,2)           DEFAULT NULL    COMMENT '总评得分',
  comment        TEXT                   DEFAULT NULL    COMMENT '总体意见',
  status         TINYINT       NOT NULL DEFAULT 1      COMMENT '0待提交 1已提交 2已抽检',
  create_time    DATETIME               DEFAULT NULL    COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_review_project (project_id, reviewee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='同伴评审单';

CREATE TABLE IF NOT EXISTS edu_peer_review_item (
  id         BIGINT        NOT NULL                 COMMENT '主键',
  review_id  BIGINT        NOT NULL                 COMMENT '评审单ID',
  criterion  VARCHAR(100)  NOT NULL                 COMMENT '评审指标',
  score      DECIMAL(5,2)           DEFAULT NULL    COMMENT '分项得分',
  comment    VARCHAR(500)           DEFAULT NULL    COMMENT '分项意见',
  PRIMARY KEY (id),
  KEY idx_review_item (review_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评审分项';

CREATE TABLE IF NOT EXISTS edu_advisor_student (
  id            BIGINT        NOT NULL                 COMMENT '主键',
  advisor_id    BIGINT        NOT NULL                 COMMENT '导师ID',
  student_id    BIGINT        NOT NULL                 COMMENT '学生ID',
  relation_type VARCHAR(20)   NOT NULL DEFAULT 'advisor' COMMENT 'advisor/counselor',
  assign_time   DATETIME               DEFAULT NULL    COMMENT '分配时间',
  status        TINYINT       NOT NULL DEFAULT 0      COMMENT '0在导 1已结项',
  PRIMARY KEY (id),
  UNIQUE KEY uk_advisor_student (advisor_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导师学生关系';

CREATE TABLE IF NOT EXISTS edu_risk_flag (
  id            BIGINT        NOT NULL                 COMMENT '主键',
  student_id    BIGINT        NOT NULL                 COMMENT '学生ID',
  course_id     BIGINT                 DEFAULT NULL    COMMENT '课程ID',
  risk_type     VARCHAR(20)   NOT NULL                 COMMENT 'late/decline/absent/fail',
  level         TINYINT       NOT NULL DEFAULT 1      COMMENT '风险等级1-3',
  detail        VARCHAR(500)           DEFAULT NULL    COMMENT '触发依据',
  status        TINYINT       NOT NULL DEFAULT 0      COMMENT '0关注 1已约谈 2已解除',
  detected_time DATETIME               DEFAULT NULL    COMMENT '触发时间',
  PRIMARY KEY (id),
  KEY idx_risk_student (student_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学业预警';

-- 菜单
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 1977000000000000430 AND 1977000000000000440;
DELETE FROM sys_menu WHERE menu_id BETWEEN 1977000000000000430 AND 1977000000000000440;

-- 学生端
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time) VALUES
(1977000000000000430, '学习计划', 1977000000000000200, 13, 'study-plan', 'edu/study-plan/index', 1, 0, 'C', '0', '0', 'education:plan:own', 'ep:calendar', 1, NOW()),
(1977000000000000431, '项目团队', 1977000000000000200, 14, 'project', 'edu/project/index', 1, 0, 'C', '0', '0', 'education:project:list', 'ep:user', 1, NOW()),
(1977000000000000432, '成果库', 1977000000000000200, 15, 'library', 'edu/library/index', 1, 0, 'C', '0', '0', 'education:deliverable:list', 'ep:folder-opened', 1, NOW()),
(1977000000000000433, '同伴评审', 1977000000000000200, 16, 'peer-review', 'edu/peer-review/index', 1, 0, 'C', '0', '0', 'education:review:peer', 'ep:audit', 1, NOW());

-- 教师端
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time) VALUES
(1977000000000000434, '项目管理', 2073682829139914754, 24, 'project', 'edu/project/index', 1, 0, 'C', '0', '0', 'education:project:list', 'ep:user', 1, NOW()),
(1977000000000000435, '导师关注', 2073682829139914754, 25, 'advisor', 'edu/advisor/index', 1, 0, 'C', '0', '0', 'education:advisor:view', 'ep:eye', 1, NOW()),
(1977000000000000436, '督导总览', 2073682829139914754, 26, 'supervisor', 'edu/supervisor/index', 1, 0, 'C', '0', '0', 'education:supervisor:view', 'ep:data-line', 1, NOW());

-- 按钮
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time) VALUES
(1977000000000000437, '项目维护', 1977000000000000434, 1, '#', '', 1, 0, 'F', '0', '0', 'education:project:edit', '#', 1, NOW()),
(1977000000000000438, '加入团队', 1977000000000000431, 1, '#', '', 1, 0, 'F', '0', '0', 'education:project:join', '#', 1, NOW()),
(1977000000000000439, '上传成果', 1977000000000000431, 2, '#', '', 1, 0, 'F', '0', '0', 'education:deliverable:add', '#', 1, NOW()),
(1977000000000000440, '预警处理', 1977000000000000435, 1, '#', '', 1, 0, 'F', '0', '0', 'education:risk:handle', '#', 1, NOW());

-- 授权
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100, 1977000000000000434),
(100, 1977000000000000435),
(100, 1977000000000000436),
(100, 1977000000000000437),
(100, 1977000000000000440),
(101, 1977000000000000430),
(101, 1977000000000000431),
(101, 1977000000000000432),
(101, 1977000000000000433),
(101, 1977000000000000438),
(101, 1977000000000000439);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000430),
(1, 1977000000000000431),
(1, 1977000000000000432),
(1, 1977000000000000433),
(1, 1977000000000000434),
(1, 1977000000000000435),
(1, 1977000000000000436),
(1, 1977000000000000437),
(1, 1977000000000000438),
(1, 1977000000000000439),
(1, 1977000000000000440);
