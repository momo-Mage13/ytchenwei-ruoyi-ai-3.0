-- =====================================================================
-- edu_v8_course_center.sql  P12 课程中心升级
-- 课程配套资料（课件/教案/教材）+ 课程知识库绑定 + 课程知识图谱 + 选课管理
-- 幂等脚本，可重复执行
-- =====================================================================

-- 1. 课程配套资料表（每行一个附件，分类管理）
-- 审计列与 BaseEntity 对齐：create_dept/create_by/update_by 均为 BIGINT
CREATE TABLE IF NOT EXISTS edu_course_material (
  id            BIGINT       NOT NULL                COMMENT '资料ID（雪花ID）',
  course_id     BIGINT       NOT NULL                COMMENT '课程ID',
  category      VARCHAR(20)  NOT NULL DEFAULT 'other' COMMENT '分类（courseware课件/lesson_plan教案/textbook教材/other其他）',
  title         VARCHAR(200) NOT NULL                COMMENT '资料标题',
  attachment_id BIGINT       NOT NULL                COMMENT '附件ID（edu_attachment.id）',
  sort          INT                   DEFAULT 0      COMMENT '排序',
  create_dept   BIGINT                DEFAULT NULL   COMMENT '创建部门',
  create_by     BIGINT                DEFAULT NULL   COMMENT '创建者',
  create_time   DATETIME              DEFAULT NULL   COMMENT '创建时间',
  update_by     BIGINT                DEFAULT NULL   COMMENT '更新者',
  update_time   DATETIME              DEFAULT NULL   COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程配套资料表';

-- 2. 课程知识图表（DeepSeek抽取实体关系，JSON存储，G6渲染）
CREATE TABLE IF NOT EXISTS edu_course_graph (
  id             BIGINT      NOT NULL                COMMENT '主键（雪花ID）',
  course_id      BIGINT      NOT NULL                COMMENT '课程ID',
  status         CHAR(1)              DEFAULT '0'    COMMENT '状态（0未构建 1构建中 2就绪 3失败）',
  nodes          LONGTEXT             DEFAULT NULL   COMMENT '节点JSON数组 [{id,label,type,description}]',
  edges          LONGTEXT             DEFAULT NULL   COMMENT '边JSON数组 [{source,target,label,weight}]',
  entity_count   INT                  DEFAULT 0      COMMENT '实体数',
  relation_count INT                  DEFAULT 0      COMMENT '关系数',
  build_time     DATETIME             DEFAULT NULL   COMMENT '最近构建时间',
  error_msg      VARCHAR(500)         DEFAULT NULL   COMMENT '失败原因',
  create_dept    BIGINT               DEFAULT NULL   COMMENT '创建部门',
  create_by      BIGINT               DEFAULT NULL   COMMENT '创建者',
  create_time    DATETIME             DEFAULT NULL   COMMENT '创建时间',
  update_by      BIGINT               DEFAULT NULL   COMMENT '更新者',
  update_time    DATETIME             DEFAULT NULL   COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程知识图表';

-- 3. edu_course 增加课程知识库绑定列
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'edu_course' AND COLUMN_NAME = 'knowledge_id');
SET @ddl := IF(@col_exists = 0,
  'ALTER TABLE edu_course ADD COLUMN knowledge_id BIGINT DEFAULT NULL COMMENT ''课程知识库ID（knowledge_info.id）''',
  'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. edu_enrollment 选课表（此前只有种子数据无建表DDL，按 EduEnrollment 域重建；种子行已存在故 IF NOT EXISTS 安全）
CREATE TABLE IF NOT EXISTS edu_enrollment (
  id              BIGINT       NOT NULL               COMMENT '主键（雪花ID）',
  student_id      BIGINT       NOT NULL               COMMENT '学生ID（edu_student.id）',
  course_id       BIGINT       NOT NULL               COMMENT '课程ID',
  enroll_time     DATETIME              DEFAULT NULL  COMMENT '选课时间',
  progress        INT                   DEFAULT 0     COMMENT '进度（预留）',
  status          VARCHAR(20)           DEFAULT 'enrolled' COMMENT '状态（enrolled在修 dropped退课）',
  last_study_time DATETIME              DEFAULT NULL  COMMENT '最近学习时间',
  create_time     DATETIME              DEFAULT NULL  COMMENT '创建时间',
  update_time     DATETIME              DEFAULT NULL  COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_student (student_id),
  KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课关系表';

-- ----------------------------------------------------------------------------
-- 二、菜单（1977% 0300 段）
-- ----------------------------------------------------------------------------

-- 学生端：课程学习（列表 + 隐藏详情页），挂学生工作台 1977000000000000200
DELETE FROM sys_role_menu WHERE menu_id IN (1977000000000000300, 1977000000000000301);
DELETE FROM sys_menu WHERE menu_id IN (1977000000000000300, 1977000000000000301);
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time) VALUES
(1977000000000000300, '课程学习', 1977000000000000200, 0, 'course', 'edu/course-learning/index', 1, 0, 'C', '0', '0', 'education:course:my', 'book', 1, NOW()),
(1977000000000000301, '课程详情', 1977000000000000200, 1, 'detail', 'edu/course-learning/detail', 1, 0, 'C', '1', '0', 'education:course:my', '#', 1, NOW());

-- 教师端：课程内容管理按钮，挂课程信息 2012
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 1977000000000000310 AND 1977000000000000317;
DELETE FROM sys_menu WHERE menu_id BETWEEN 1977000000000000310 AND 1977000000000000317;
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time) VALUES
(1977000000000000310, '课程资料查询', 2012, 7, '#', '', 1, 0, 'F', '0', '0', 'education:courseMaterial:list',       '#', 1, NOW()),
(1977000000000000311, '课程资料新增', 2012, 8, '#', '', 1, 0, 'F', '0', '0', 'education:courseMaterial:add',        '#', 1, NOW()),
(1977000000000000312, '课程资料删除', 2012, 9, '#', '', 1, 0, 'F', '0', '0', 'education:courseMaterial:remove',     '#', 1, NOW()),
(1977000000000000313, '课程知识库管理', 2012, 10, '#', '', 1, 0, 'F', '0', '0', 'education:courseKb:manage',         '#', 1, NOW()),
(1977000000000000314, '课程图谱管理', 2012, 11, '#', '', 1, 0, 'F', '0', '0', 'education:courseGraph:manage',        '#', 1, NOW()),
(1977000000000000315, '选课名单查询', 2012, 12, '#', '', 1, 0, 'F', '0', '0', 'education:courseEnrollment:list',     '#', 1, NOW()),
(1977000000000000316, '选课名单添加', 2012, 13, '#', '', 1, 0, 'F', '0', '0', 'education:courseEnrollment:add',      '#', 1, NOW()),
(1977000000000000317, '选课名单移除', 2012, 14, '#', '', 1, 0, 'F', '0', '0', 'education:courseEnrollment:remove',   '#', 1, NOW());

-- ----------------------------------------------------------------------------
-- 三、角色授权
-- ----------------------------------------------------------------------------
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(101, 1977000000000000300), (101, 1977000000000000301),
(100, 1977000000000000310), (100, 1977000000000000311), (100, 1977000000000000312),
(100, 1977000000000000313), (100, 1977000000000000314), (100, 1977000000000000315),
(100, 1977000000000000316), (100, 1977000000000000317);

-- admin（角色1）同步补齐
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000300), (1, 1977000000000000301),
(1, 1977000000000000310), (1, 1977000000000000311), (1, 1977000000000000312),
(1, 1977000000000000313), (1, 1977000000000000314), (1, 1977000000000000315),
(1, 1977000000000000316), (1, 1977000000000000317);
