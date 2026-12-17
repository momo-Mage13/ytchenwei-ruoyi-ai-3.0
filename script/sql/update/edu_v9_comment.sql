-- ----------------------------------------------------------------------------
-- edu_v9_comment.sql —— 3.0 二期 D5 评语辅助生成（幂等，可重跑）
-- 教师端菜单：评语生成（挂教学工作台 2073682829139914754 下）
-- ----------------------------------------------------------------------------

DELETE FROM sys_role_menu WHERE menu_id = 1977000000000000370;
DELETE FROM sys_menu WHERE menu_id = 1977000000000000370;

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000370, '评语生成', 2073682829139914754, 19, 'comment', 'edu/comment/index', 1, 0, 'C', '0', '0', 'education:comment:generate', 'ep:edit', 1, NOW());

-- 授权：教师 100；admin 1
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (100, 1977000000000000370);
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 1977000000000000370);
