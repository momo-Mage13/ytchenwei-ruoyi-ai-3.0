-- ----------------------------------------------------------------------------
-- edu_v9_mastery.sql —— 3.0 二期 A5 课程掌握度与能力档案（幂等，可重跑）
-- 学生端菜单：能力档案（挂学生工作台 1977000000000000200 下）
-- 复用已有权限 education:analytics:my，无需新增按钮权限
-- ----------------------------------------------------------------------------

DELETE FROM sys_role_menu WHERE menu_id = 1977000000000000350;
DELETE FROM sys_menu WHERE menu_id = 1977000000000000350;

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000350, '能力档案', 1977000000000000200, 5, 'mastery', 'edu/mastery/index', 1, 0, 'C', '0', '0', 'education:analytics:my', 'ep:trend-charts', 1, NOW());

-- 授权：学生 101；admin 1
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (101, 1977000000000000350);
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 1977000000000000350);
