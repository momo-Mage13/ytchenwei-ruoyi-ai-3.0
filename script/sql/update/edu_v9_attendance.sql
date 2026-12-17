-- ----------------------------------------------------------------------------
-- edu_v9_attendance.sql —— 3.0 二期 B1/B4 课堂出勤（幂等，可重跑）
-- 复用已有 edu_attendance 表，仅补菜单与权限
-- 状态约定：1出勤 2迟到 3请假 4旷课 5未记录（教师发起后的初始态）
-- ----------------------------------------------------------------------------

DELETE FROM sys_role_menu WHERE menu_id IN (1977000000000000360, 1977000000000000361, 1977000000000000362, 1977000000000000363);
DELETE FROM sys_menu WHERE menu_id IN (1977000000000000360, 1977000000000000361, 1977000000000000362, 1977000000000000363);

-- 教师端：考勤管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000360, '考勤管理', 2073682829139914754, 18, 'attendance', 'edu/attendance/index', 1, 0, 'C', '0', '0', 'education:attendance:list', 'ep:calendar', 1, NOW());

-- 教师端按钮：发起考勤 / 修改状态
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000362, '发起考勤', 1977000000000000360, 1, '#', '', 1, 0, 'F', '0', '0', 'education:attendance:launch', '#', 1, NOW());

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000363, '修改考勤', 1977000000000000360, 2, '#', '', 1, 0, 'F', '0', '0', 'education:attendance:edit', '#', 1, NOW());

-- 学生端：我的出勤
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000361, '我的出勤', 1977000000000000200, 6, 'attendance-mine', 'edu/attendance-mine/index', 1, 0, 'C', '0', '0', 'education:attendance:my', 'ep:checked', 1, NOW());

-- 授权
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100, 1977000000000000360),
(100, 1977000000000000362),
(100, 1977000000000000363),
(101, 1977000000000000361);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000360),
(1, 1977000000000000362),
(1, 1977000000000000363),
(1, 1977000000000000361);
