-- ============================================================
-- edu_v6_multilang.sql 多语言判分支持（幂等，可重复执行）
-- 1) 活动 language 列：edu_training_stage / edu_question / edu_homework（默认c）
-- 2) 种子：C++/Java/Python 演示编程题 + Python 演示实训（自由模式2关）
-- 菜单不变；仅操作 edu_ 段数据
-- ============================================================

-- ---------- 1. 条件加列 ----------
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'edu_training_stage' AND COLUMN_NAME = 'language');
SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE edu_training_stage ADD COLUMN language VARCHAR(20) NOT NULL DEFAULT ''c'' COMMENT ''编程语言(c/cpp/java/python)''',
    'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'edu_question' AND COLUMN_NAME = 'language');
SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE edu_question ADD COLUMN language VARCHAR(20) NOT NULL DEFAULT ''c'' COMMENT ''编程语言(c/cpp/java/python)''',
    'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'edu_homework' AND COLUMN_NAME = 'language');
SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE edu_homework ADD COLUMN language VARCHAR(20) NOT NULL DEFAULT ''c'' COMMENT ''编程语言(c/cpp/java/python)''',
    'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- 2. 多语言演示编程题（C++ / Java / Python） ----------
DELETE FROM edu_judge_case WHERE biz_type = 3 AND biz_id IN (9200000000000004021, 9200000000000004022, 9200000000000004023);
DELETE FROM edu_question WHERE id IN (9200000000000004021, 9200000000000004022, 9200000000000004023);

INSERT INTO edu_question (id, course_id, type, title, options_json, answer, analysis, starter_code, knowledge_points, difficulty, status, language, create_by) VALUES
(9200000000000004021, 9200000000000002001, 2,
 '两数求和（C++）：从标准输入读入两个整数a和b（以空格分隔），输出它们的和。\n输入样例：3 5\n输出样例：8',
 NULL, '使用cin读入、cout输出两数之和。', '考查C++流式输入输出。',
 '#include <iostream>\nusing namespace std;\nint main()\n{\n    int a, b;\n    // TODO: 读入a,b，输出两数之和\n    return 0;\n}\n',
 '9200000000000003001', 1, 1, 'cpp', 1),
(9200000000000004022, 9200000000000002001, 2,
 '两数求和（Java）：从标准输入读入两个整数a和b（以空格分隔），输出它们的和。注意：公开类名必须为 Main。\n输入样例：3 5\n输出样例：8',
 NULL, '使用Scanner读入、System.out.println输出。', '考查Java标准输入输出与类Main约定。',
 'import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt(), b = sc.nextInt();\n        // TODO: 输出两数之和\n    }\n}\n',
 '9200000000000003001', 1, 1, 'java', 1),
(9200000000000004023, 9200000000000002001, 2,
 '平均分计算（Python）：第一行输入整数n，第二行输入n个整数（空格分隔），输出平均值，保留两位小数。\n输入样例：3\n80 90 70\n输出样例：80.00',
 NULL, '使用input/split读入，格式化输出保留两位小数。', '考查Python列表与格式化输出。',
 'n = int(input())\nscores = list(map(int, input().split()))\n# TODO: 输出平均分，保留两位小数\n',
 '9200000000000003001', 1, 1, 'python', 1);

INSERT INTO edu_judge_case (id, biz_type, biz_id, name, input_text, expected_output, score_weight, sort_order, status, create_by) VALUES
(9200000000000005111, 3, 9200000000000004021, '一般用例', '3 5',   '8',      1.00, 1, 1, 1),
(9200000000000005112, 3, 9200000000000004021, '负数用例', '10 -4', '6',      1.00, 2, 1, 1),
(9200000000000005113, 3, 9200000000000004022, '一般用例', '3 5',   '8',      1.00, 1, 1, 1),
(9200000000000005114, 3, 9200000000000004022, '负数用例', '-2 9',  '7',      1.00, 2, 1, 1),
(9200000000000005115, 3, 9200000000000004023, '三个成绩', '3\n80 90 70',      '80.00',  1.00, 1, 1, 1),
(9200000000000005116, 3, 9200000000000004023, '单个成绩', '1\n100',           '100.00', 1.00, 2, 1, 1);

-- ---------- 3. Python 演示实训（自由模式，2关） ----------
DELETE FROM edu_judge_case WHERE biz_type = 4 AND biz_id IN (9200000000000007111, 9200000000000007112);
DELETE FROM edu_training_stage WHERE training_id = 9200000000000007002;
DELETE FROM edu_training WHERE id = 9200000000000007002;

INSERT INTO edu_training (id, course_id, name, intro, task_book, guide_book, gate_mode, difficulty, hours, sort_order, status, create_by) VALUES
(9200000000000007002, 9200000000000002001, 'Python数据处理入门',
 '以Python语言完成输入输出处理与成绩统计两个任务，体验与C语言不同的脚本式开发。',
 '<h3>任务书：Python数据处理入门</h3><p>本实训使用 <b>Python</b> 语言，共2关：</p><ul><li>第1关：输入输出与求和——掌握 input/split 与 print；</li><li>第2关：成绩统计——掌握列表、循环与格式化输出。</li></ul><p>自由模式：两关可任意顺序挑战。</p>',
 '<h3>指导书</h3><p>1. Python无需编译，写完直接「运行」自定义输入测试；</p><p>2. input() 读入的是字符串，需用 int()/map(int, ...) 转换；</p><p>3. 保留两位小数可用 f&quot;{x:.2f}&quot; 格式化；</p><p>4. 提交后系统逐用例判定并给出AI评语。</p>',
 0, 1, 2, 2, 1, 1);

INSERT INTO edu_training_stage (id, training_id, name, description, guidance, starter_code, knowledge_points, pass_score, sort_order, status, language, create_by) VALUES
(9200000000000007111, 9200000000000007002, '第1关：输入输出与求和',
 '从标准输入读入两个整数（空格分隔），输出它们的和。',
 '<p>第1步：a, b = map(int, input().split()) 读入两个整数；</p><p>第2步：print(a + b) 输出结果。</p>',
 'a, b = map(int, input().split())\n# TODO: 输出 a+b\n',
 '9200000000000003001', 60, 1, 1, 'python', 1),
(9200000000000007112, 9200000000000007002, '第2关：成绩统计',
 '第一行输入整数n，第二行输入n个成绩整数（空格分隔）。输出 sum=总和,avg=平均值（保留两位小数），格式与C语言实训一致，如：sum=240,avg=80.00',
 '<p>第1步：n = int(input())；scores = list(map(int, input().split()))；</p><p>第2步：s = sum(scores)；avg = s / n；</p><p>第3步：print(f&quot;sum={s},avg={avg:.2f}&quot;)。</p>',
 'n = int(input())\nscores = list(map(int, input().split()))\n# TODO: 输出 sum=...,avg=...（avg保留两位小数）\n',
 '9200000000000003003', 60, 2, 1, 'python', 1);

INSERT INTO edu_judge_case (id, biz_type, biz_id, name, input_text, expected_output, score_weight, sort_order, status, create_by) VALUES
(9200000000000007211, 4, 9200000000000007111, '一般输入', '3 5',   '8', 1.00, 1, 1, 1),
(9200000000000007212, 4, 9200000000000007111, '负数输入', '10 -4', '6', 1.00, 2, 1, 1),
(9200000000000007213, 4, 9200000000000007112, '三个成绩', '3\n80 90 70', 'sum=240,avg=80.00', 1.00, 1, 1, 1),
(9200000000000007214, 4, 9200000000000007112, '两个成绩', '2\n50 70',    'sum=120,avg=60.00', 1.00, 2, 1, 1);
