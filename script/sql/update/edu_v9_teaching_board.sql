-- ----------------------------------------------------------------------------
-- edu_v9_teaching_board.sql —— 3.0 一期 D3 教学质量与学情看板（幂等，可重跑）
-- 教师端菜单：教学质量看板（挂教学工作台 2073682829139914754 下）
-- ----------------------------------------------------------------------------

DELETE FROM sys_role_menu WHERE menu_id = 1977000000000000310;
DELETE FROM sys_menu WHERE menu_id = 1977000000000000310;

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000310, '教学质量看板', 2073682829139914754, 15, 'teaching-board', 'edu/teaching-board/index', 1, 0, 'C', '0', '0', 'education:analytics:board', 'ep:data-analysis', 1, NOW());

-- 授权：教师角色 100；admin 1 同步
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (100, 1977000000000000310);
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 1977000000000000310);
