-- 教学管理模块：知识库管理 + 智能答疑（兼容当前 ruoyi-ai 表结构）
-- 兼容点：
-- 1) sys_menu 无 route_name 字段
-- 2) sys_menu.menu_id 非自增，需要手工生成
-- 3) sys_config.config_id 非自增，需要手工生成

SET @create_dept := 103;
SET @create_by := 1;
SET @next_menu_id := (SELECT IFNULL(MAX(menu_id), 1000) FROM sys_menu);

-- 1) 新增目录：教学管理
INSERT INTO sys_menu(
  menu_id, menu_name, parent_id, order_num, path, component, query_param,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_dept, create_by, create_time, update_by, update_time, remark
)
SELECT
  @next_menu_id := @next_menu_id + 1,
  '教学管理', 0, 95, 'teaching', '', '',
  1, 0, 'M', '0', '0', '', 'ep:reading',
  @create_dept, @create_by, NOW(), NULL, NULL, '教学管理目录'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE path = 'teaching' AND menu_type = 'M'
);

SET @teaching_parent_id := (
  SELECT menu_id FROM sys_menu WHERE path = 'teaching' AND menu_type = 'M' LIMIT 1
);

-- 2) 二级菜单：知识库管理
INSERT INTO sys_menu(
  menu_id, menu_name, parent_id, order_num, path, component, query_param,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_dept, create_by, create_time, update_by, update_time, remark
)
SELECT
  @next_menu_id := @next_menu_id + 1,
  '知识库管理', @teaching_parent_id, 1, 'knowledge-base', 'teaching/knowledge-base/index', '',
  1, 0, 'C', '0', '0', 'teaching:knowledge:list', 'ep:files',
  @create_dept, @create_by, NOW(), NULL, NULL, '教学知识库管理'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE path = 'knowledge-base' AND parent_id = @teaching_parent_id
);

-- 3) 二级菜单：智能答疑
INSERT INTO sys_menu(
  menu_id, menu_name, parent_id, order_num, path, component, query_param,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_dept, create_by, create_time, update_by, update_time, remark
)
SELECT
  @next_menu_id := @next_menu_id + 1,
  '智能答疑', @teaching_parent_id, 2, 'qa', 'teaching/qa/index', '',
  1, 0, 'C', '0', '0', 'teaching:qa:ask', 'ep:chat-dot-round',
  @create_dept, @create_by, NOW(), NULL, NULL, '教学智能答疑'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE path = 'qa' AND parent_id = @teaching_parent_id
);

SET @knowledge_menu_id := (
  SELECT menu_id FROM sys_menu WHERE parent_id = @teaching_parent_id AND path = 'knowledge-base' LIMIT 1
);

-- 4) 按钮权限：知识库查询
INSERT INTO sys_menu(
  menu_id, menu_name, parent_id, order_num, path, component, query_param,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_dept, create_by, create_time, update_by, update_time, remark
)
SELECT
  @next_menu_id := @next_menu_id + 1,
  '知识库查询', @knowledge_menu_id, 1, '', '', '',
  1, 0, 'F', '0', '0', 'teaching:knowledge:list', '#',
  @create_dept, @create_by, NOW(), NULL, NULL, ''
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE parent_id = @knowledge_menu_id AND perms = 'teaching:knowledge:list'
);

-- 5) 按钮权限：知识库新增
INSERT INTO sys_menu(
  menu_id, menu_name, parent_id, order_num, path, component, query_param,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_dept, create_by, create_time, update_by, update_time, remark
)
SELECT
  @next_menu_id := @next_menu_id + 1,
  '知识库新增', @knowledge_menu_id, 2, '', '', '',
  1, 0, 'F', '0', '0', 'teaching:knowledge:add', '#',
  @create_dept, @create_by, NOW(), NULL, NULL, ''
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE parent_id = @knowledge_menu_id AND perms = 'teaching:knowledge:add'
);

-- 6) 按钮权限：知识库删除
INSERT INTO sys_menu(
  menu_id, menu_name, parent_id, order_num, path, component, query_param,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_dept, create_by, create_time, update_by, update_time, remark
)
SELECT
  @next_menu_id := @next_menu_id + 1,
  '知识库删除', @knowledge_menu_id, 3, '', '', '',
  1, 0, 'F', '0', '0', 'teaching:knowledge:remove', '#',
  @create_dept, @create_by, NOW(), NULL, NULL, ''
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE parent_id = @knowledge_menu_id AND perms = 'teaching:knowledge:remove'
);

-- 7) 按钮权限：文档上传
INSERT INTO sys_menu(
  menu_id, menu_name, parent_id, order_num, path, component, query_param,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_dept, create_by, create_time, update_by, update_time, remark
)
SELECT
  @next_menu_id := @next_menu_id + 1,
  '文档上传', @knowledge_menu_id, 4, '', '', '',
  1, 0, 'F', '0', '0', 'teaching:knowledge:upload', '#',
  @create_dept, @create_by, NOW(), NULL, NULL, ''
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE parent_id = @knowledge_menu_id AND perms = 'teaching:knowledge:upload'
);

SET @qa_menu_id := (
  SELECT menu_id FROM sys_menu WHERE parent_id = @teaching_parent_id AND path = 'qa' LIMIT 1
);

-- 8) 按钮权限：发起提问
INSERT INTO sys_menu(
  menu_id, menu_name, parent_id, order_num, path, component, query_param,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_dept, create_by, create_time, update_by, update_time, remark
)
SELECT
  @next_menu_id := @next_menu_id + 1,
  '发起提问', @qa_menu_id, 1, '', '', '',
  1, 0, 'F', '0', '0', 'teaching:qa:ask', '#',
  @create_dept, @create_by, NOW(), NULL, NULL, ''
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE parent_id = @qa_menu_id AND perms = 'teaching:qa:ask'
);

-- 9) 教学问答会话表
CREATE TABLE IF NOT EXISTS teaching_qa_session (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  knowledge_id BIGINT NOT NULL COMMENT '知识库ID',
  title VARCHAR(255) DEFAULT NULL COMMENT '会话标题',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_knowledge_id (knowledge_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学问答会话';

-- 10) 教学问答消息表
CREATE TABLE IF NOT EXISTS teaching_qa_message (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  session_id BIGINT NOT NULL COMMENT '会话ID',
  role VARCHAR(32) NOT NULL COMMENT 'user/assistant/system',
  content MEDIUMTEXT NOT NULL COMMENT '消息内容',
  references_json JSON DEFAULT NULL COMMENT '引用片段JSON',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_session_id (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学问答消息';

-- 11) 配置项示例（不写入真实Key）
SET @next_config_id := (SELECT IFNULL(MAX(config_id), 0) FROM sys_config);
INSERT INTO sys_config(
  config_id, tenant_id, config_name, config_key, config_value, config_type,
  create_dept, create_by, create_time, update_by, update_time, remark
)
SELECT
  @next_config_id := @next_config_id + 1,
  '000000', '教学答疑 DeepSeek 模型', 'teaching.qa.deepseek-model', 'deepseek-chat', 'N',
  @create_dept, @create_by, NOW(), NULL, NULL, '教学答疑默认模型'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_config WHERE config_key = 'teaching.qa.deepseek-model'
);
