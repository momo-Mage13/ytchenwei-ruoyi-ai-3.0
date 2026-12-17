-- ----------------------------------------------------------------------------
-- edu_v5_p5_perms.sql —— P5 档案层补充权限（幂等，可重跑）
-- 1. 学生端个性化推荐按钮权限（挂在学习首页下）
-- 2. 教师端成绩册权重配置保存权限（挂在期末汇总下）
-- ----------------------------------------------------------------------------

-- 1. 推荐按钮（学习首页 1977000000000000210 子按钮）
DELETE FROM sys_role_menu WHERE menu_id = 1977000000000000211;
DELETE FROM sys_menu WHERE menu_id = 1977000000000000211;
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000211, '个性化推荐', 1977000000000000210, 1, '#', '', 1, 0, 'F', '0', '0', 'education:recommendation:my', '#', 1, NOW());

-- 2. 成绩册权重配置按钮（期末汇总 1977000000000000150 子按钮）
DELETE FROM sys_role_menu WHERE menu_id = 1977000000000000153;
DELETE FROM sys_menu WHERE menu_id = 1977000000000000153;
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (1977000000000000153, '成绩权重设置', 1977000000000000150, 3, '#', '', 1, 0, 'F', '0', '0', 'education:gradebook:edit', '#', 1, NOW());

-- 3. 授权：推荐按钮→学生角色(101)；权重按钮→教师角色(100)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(101, 1977000000000000211),
(100, 1977000000000000153);

-- 4. admin（角色1）同步补齐
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000211),
(1, 1977000000000000153);

-- 5. 学生导入按钮（学生管理 2018 子按钮，教师角色）
DELETE FROM sys_role_menu WHERE menu_id = 2024;
DELETE FROM sys_menu WHERE menu_id = 2024;
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time)
VALUES (2024, '学生导入', 2018, 6, '#', '', 1, 0, 'F', '0', '0', 'edu:student:import', '#', 1, NOW());
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (100, 2024);
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 2024);

-- ----------------------------
-- P7 菜单修正（幂等）：学生工作台移至顶级目录；清理指向已删除页面的死菜单
-- ----------------------------
UPDATE sys_menu SET parent_id = 0, order_num = 12 WHERE menu_id = 1977000000000000200;
DELETE FROM sys_role_menu WHERE menu_id IN (
    SELECT menu_id FROM (
        SELECT menu_id FROM sys_menu WHERE menu_id = 2074027664821841922 OR parent_id = 2074027664821841922
    ) t
);
DELETE FROM sys_menu WHERE menu_id = 2074027664821841922 OR parent_id = 2074027664821841922;

-- ----------------------------
-- P8 教材知识库修复（幂等）：菜单组件指向重建后的知识库页面；教师可增删上传，学生只读列表
-- ----------------------------
UPDATE sys_menu SET component = 'teaching/knowledge-base/index' WHERE menu_id = 2073690749609054210;
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 1977000000000000290 AND 1977000000000000293;
DELETE FROM sys_menu WHERE menu_id BETWEEN 1977000000000000290 AND 1977000000000000293;
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_time) VALUES
(1977000000000000290, '知识库查询', 2073690749609054210, 1, '#', '', 1, 0, 'F', '0', '0', 'teaching:knowledge:list',   '#', 1, NOW()),
(1977000000000000291, '知识库新增', 2073690749609054210, 2, '#', '', 1, 0, 'F', '0', '0', 'teaching:knowledge:add',    '#', 1, NOW()),
(1977000000000000292, '知识库上传', 2073690749609054210, 3, '#', '', 1, 0, 'F', '0', '0', 'teaching:knowledge:upload', '#', 1, NOW()),
(1977000000000000293, '知识库删除', 2073690749609054210, 4, '#', '', 1, 0, 'F', '0', '0', 'teaching:knowledge:remove', '#', 1, NOW());
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100, 1977000000000000290), (100, 1977000000000000291), (100, 1977000000000000292), (100, 1977000000000000293),
(101, 1977000000000000290);
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1977000000000000290), (1, 1977000000000000291), (1, 1977000000000000292), (1, 1977000000000000293);

-- ----------------------------
-- P8 演示知识库种子（幂等）：答疑页演示数据，已存在同名知识库则跳过
-- ----------------------------
INSERT INTO knowledge_info (kid, uid, kname, share, description, retrieve_limit, text_block_size, vector_model_name, system_prompt, create_time)
SELECT 'edu-demo-kb', 100, 'C语言程序设计课程知识库', 1, '程序设计课程配套教材知识点知识库，供智能答疑检索', 5, 512, 'milvus', '你是C语言程序设计课程助教，请依据参考资料用中文清晰作答。', NOW()
WHERE NOT EXISTS (SELECT 1 FROM knowledge_info WHERE kname = 'C语言程序设计课程知识库');

INSERT INTO knowledge_fragment (kid, fid, idx, content, create_time)
SELECT 'edu-demo-kb', f.fid, f.idx, f.content, NOW() FROM (
    SELECT 'edu-demo-1' AS fid, 1 AS idx, 'scanf 函数用于从标准输入读取数据，printf 函数用于格式化输出。scanf 使用 %d 读取整数、%f 读取浮点数；printf 通过格式控制字符串输出。使用 scanf 时普通变量前需加取地址符 &，数组名本身即地址无需加 &。' AS content
    UNION ALL SELECT 'edu-demo-2', 2, 'for 循环是 C 语言最常用的计数循环，由初始化、循环条件、步进表达式三部分组成，常配合数组完成批量数据的累加与统计。'
    UNION ALL SELECT 'edu-demo-3', 3, '指针是存放地址的变量，数组名代表首元素地址；通过指针可以间接访问内存，数组下标访问等价于指针偏移访问。'
) f
WHERE EXISTS (SELECT 1 FROM knowledge_info WHERE kid = 'edu-demo-kb')
  AND NOT EXISTS (SELECT 1 FROM knowledge_fragment WHERE kid = 'edu-demo-kb');
