-- ----------------------------------------------------------------------------
-- edu_v9_guide.sql —— 3.0 二期 G3 上手引导（幂等）
-- ----------------------------------------------------------------------------

DELETE FROM sys_role_menu WHERE menu_id IN (1977000000000000420, 1977000000000000421);
DELETE FROM sys_menu WHERE menu_id IN (1977000000000000420, 1977000000000000421);

-- 学生端
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000420, '上手引导', 1977000000000000200, 1, 'guide', 'edu/guide/index', 1, 0, 'C', '0', '0', 'education:guide:view', 'ep:compass', 1, NOW());

-- 教师端
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000421, '上手引导', 2073682829139914754, 1, 'guide', 'edu/guide/index', 1, 0, 'C', '0', '0', 'education:guide:view', 'ep:compass', 1, NOW());

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100, 1977000000000000421),
(101, 1977000000000000420);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000420),
(1, 1977000000000000421);
