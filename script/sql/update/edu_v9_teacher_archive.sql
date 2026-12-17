-- ----------------------------------------------------------------------------
-- edu_v9_teacher_archive.sql —— 3.0 二期 D4 学生学业档案（幂等，可重跑）
-- 教师端菜单：学生学业档案（挂教学工作台 2073682829139914754 下）
-- ----------------------------------------------------------------------------

DELETE FROM sys_role_menu WHERE menu_id = 1977000000000000330;
DELETE FROM sys_menu WHERE menu_id = 1977000000000000330;

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000330, '学生学业档案', 2073682829139914754, 17, 'teacher-archive', 'edu/teacher-archive/index', 1, 0, 'C', '0', '0', 'education:analytics:archive', 'ep:folder-opened', 1, NOW());

-- 授权：教师 100；admin 1
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (100, 1977000000000000330);
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 1977000000000000330);
