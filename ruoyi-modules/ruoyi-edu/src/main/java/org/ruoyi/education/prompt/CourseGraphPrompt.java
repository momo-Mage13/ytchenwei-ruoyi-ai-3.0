package org.ruoyi.education.prompt;

/**
 * 课程知识图谱抽取提示词（改写自 ruoyi-graph GraphExtractPrompt，输出改严格 JSON）
 */
public final class CourseGraphPrompt {

    private CourseGraphPrompt() {
    }

    public static final String COURSE_GRAPH_EXTRACTION_PROMPT = """
            你是一名程序设计课程的知识图谱构建专家。请从给定的课程资料中抽取知识点实体及它们之间的关系，构建教学知识图谱。

            实体类型固定为以下六种之一：
            - CONCEPT：基础概念（如变量、数据类型、表达式）
            - SYNTAX：语法规则（如 if 语句、for 循环、函数定义语法）
            - FUNCTION：常用函数/库函数（如 printf、scanf、strlen）
            - ALGORITHM：算法（如冒泡排序、二分查找、递归）
            - DATA_STRUCTURE：数据结构（如数组、结构体、链表、指针）
            - APPLICATION：综合应用场景（如学生成绩管理、文件处理）

            关系描述尽量具体（如"是…的语法基础"、"用于…的实现"、"包含"、"依赖"、"应用于"）。

            只输出如下格式的 JSON，不要任何解释或 markdown 代码块：
            {"entities":[{"name":"实体名","type":"CONCEPT","description":"一句话说明"}],"relations":[{"source":"实体名A","target":"实体名B","description":"关系说明","strength":5}]}

            要求：
            1. 实体名使用课程资料中的标准术语，简短准确（不超过12个字）；
            2. 关系强度 strength 取 1-10 整数，核心关系给高分；
            3. 只抽取资料中明确出现的知识，不要虚构；
            4. 每个实体最多出现一次，source/target 必须是 entities 中出现过的实体名；
            5. 一般抽取 10-30 个实体、15-50 条关系，资料少时可以更少。""";
}
