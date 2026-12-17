# -*- coding: utf-8 -*-
"""
生成《智慧教学平台 课程设计实践报告》Word 模板。

要点：
- 整体架构相关章节（项目概述 / 需求分析 / 总体设计）每位学生都要写完整；
- 个人负责模块章节（详细设计 / 实现 / 测试）仅写本人负责的模块；
- 文档预设中文字体、标题样式、目录占位、字段指引。
"""

from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.enum.table import WD_ALIGN_VERTICAL, WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn, nsmap
from docx.oxml import OxmlElement


# ----------------------- 样式辅助 -----------------------

def set_run_font(run, font_name='宋体', size=12, bold=False, color=None):
    run.font.name = font_name
    run.font.size = Pt(size)
    run.font.bold = bold
    if color:
        run.font.color.rgb = color
    rPr = run._element.get_or_add_rPr()
    rFonts = rPr.find(qn('w:rFonts'))
    if rFonts is None:
        rFonts = OxmlElement('w:rFonts')
        rPr.append(rFonts)
    rFonts.set(qn('w:eastAsia'), font_name)
    rFonts.set(qn('w:ascii'), font_name)
    rFonts.set(qn('w:hAnsi'), font_name)


def add_para(doc, text='', font='宋体', size=12, bold=False, align=None,
             first_line_indent=True, color=None, line_spacing=1.5, space_after=0):
    p = doc.add_paragraph()
    if align is not None:
        p.alignment = align
    pf = p.paragraph_format
    pf.line_spacing = line_spacing
    pf.space_after = Pt(space_after)
    if first_line_indent:
        pf.first_line_indent = Pt(size * 2)
    if text:
        run = p.add_run(text)
        set_run_font(run, font, size, bold, color)
    return p


def add_heading(doc, text, level=1):
    """level 1/2/3 一/二/三级标题，使用项目内置 Heading 样式以便目录自动收录。"""
    style_name = f'Heading {level}'
    p = doc.add_paragraph(style=style_name)
    p.paragraph_format.space_before = Pt(12)
    p.paragraph_format.space_after = Pt(6)
    run = p.add_run(text)
    sizes = {1: 16, 2: 14, 3: 13}
    fonts = {1: '黑体', 2: '黑体', 3: '黑体'}
    set_run_font(run, fonts[level], sizes[level], bold=True,
                 color=RGBColor(0, 0, 0))
    return p


def add_placeholder(doc, text):
    """灰色斜体占位提示，学生据此填写内容。"""
    p = doc.add_paragraph()
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.first_line_indent = Pt(24)
    run = p.add_run(text)
    set_run_font(run, '仿宋', 12, bold=False, color=RGBColor(128, 128, 128))
    run.italic = True
    return p


def add_bullet(doc, text, size=12):
    p = doc.add_paragraph(style='List Bullet')
    p.paragraph_format.line_spacing = 1.5
    run = p.add_run(text)
    set_run_font(run, '宋体', size)
    return p


def add_code_block(doc, text):
    p = doc.add_paragraph()
    p.paragraph_format.line_spacing = 1.2
    p.paragraph_format.left_indent = Cm(0.5)
    run = p.add_run(text)
    set_run_font(run, 'Consolas', 10.5)
    # 浅灰底色
    pPr = p._element.get_or_add_pPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:val'), 'clear')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:fill'), 'F2F2F2')
    pPr.append(shd)
    return p


def add_table(doc, headers, rows, widths=None):
    table = doc.add_table(rows=1 + len(rows), cols=len(headers))
    table.style = 'Light Grid Accent 1'
    table.alignment = WD_TABLE_ALIGNMENT.CENTER

    hdr_cells = table.rows[0].cells
    for i, h in enumerate(headers):
        hdr_cells[i].text = ''
        para = hdr_cells[i].paragraphs[0]
        para.alignment = WD_ALIGN_PARAGRAPH.CENTER
        run = para.add_run(h)
        set_run_font(run, '黑体', 11, bold=True)
        hdr_cells[i].vertical_alignment = WD_ALIGN_VERTICAL.CENTER

    for r_idx, row in enumerate(rows, start=1):
        cells = table.rows[r_idx].cells
        for i, val in enumerate(row):
            cells[i].text = ''
            para = cells[i].paragraphs[0]
            run = para.add_run(str(val))
            set_run_font(run, '宋体', 10.5)
            cells[i].vertical_alignment = WD_ALIGN_VERTICAL.CENTER

    if widths:
        for row in table.rows:
            for i, w in enumerate(widths):
                row.cells[i].width = Cm(w)
    return table


def add_toc(doc):
    """插入 Word 域：目录。学生首次打开后右键 → 更新域 即可生成。"""
    p = doc.add_paragraph()
    run = p.add_run()
    fldChar1 = OxmlElement('w:fldChar')
    fldChar1.set(qn('w:fldCharType'), 'begin')
    instrText = OxmlElement('w:instrText')
    instrText.set(qn('xml:space'), 'preserve')
    instrText.text = r'TOC \o "1-3" \h \z \u'
    fldChar2 = OxmlElement('w:fldChar')
    fldChar2.set(qn('w:fldCharType'), 'separate')
    fldChar3 = OxmlElement('w:t')
    fldChar3.text = '【右键此处选择"更新域"以生成目录】'
    fldChar4 = OxmlElement('w:fldChar')
    fldChar4.set(qn('w:fldCharType'), 'end')

    run._element.append(fldChar1)
    run._element.append(instrText)
    run._element.append(fldChar2)
    run._element.append(fldChar3)
    run._element.append(fldChar4)
    return p


def add_page_break(doc):
    doc.add_page_break()


# ----------------------- 文档构建 -----------------------

def build():
    doc = Document()

    # 页面设置
    for section in doc.sections:
        section.top_margin = Cm(2.5)
        section.bottom_margin = Cm(2.5)
        section.left_margin = Cm(3.0)
        section.right_margin = Cm(2.5)

    # 默认正文样式
    normal = doc.styles['Normal']
    normal.font.name = '宋体'
    normal.font.size = Pt(12)
    normal._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

    # ============ 封面 ============
    for _ in range(3):
        add_para(doc, '', first_line_indent=False)

    add_para(doc, '基于 RuoYi-AI 的智慧教学平台',
             font='黑体', size=26, bold=True,
             align=WD_ALIGN_PARAGRAPH.CENTER, first_line_indent=False)
    add_para(doc, '课程设计实践报告',
             font='黑体', size=30, bold=True,
             align=WD_ALIGN_PARAGRAPH.CENTER, first_line_indent=False,
             space_after=24)

    for _ in range(2):
        add_para(doc, '', first_line_indent=False)

    # 封面信息表
    info_rows = [
        ('题　　目', '基于 RuoYi-AI 的智慧教学平台 —— 【填写本人负责模块名】模块设计与实现'),
        ('学院 / 专业', '【填写学院】 / 【填写专业】'),
        ('班　　级', '【填写班级】'),
        ('学　　号', '【填写学号】'),
        ('姓　　名', '【填写姓名】'),
        ('负责模块', '【如：4.1 学生考勤管理 / 4.2 知识库管理 / 4.3 知识图谱 / 4.4 作业智能批改 / 4.5 学生行为分析 / 4.6 学生评估报告 / 4.7 学生成绩管理 / 其他】'),
        ('小组成员', '【列出全部组员姓名 + 学号 + 分工】'),
        ('指导教师', '【填写指导教师姓名】'),
        ('完成日期', '2026 年 【月】 月 【日】 日'),
    ]
    info_table = doc.add_table(rows=len(info_rows), cols=2)
    info_table.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i, (k, v) in enumerate(info_rows):
        cells = info_table.rows[i].cells
        cells[0].width = Cm(4)
        cells[1].width = Cm(11)
        cells[0].text = ''
        cells[1].text = ''
        p1 = cells[0].paragraphs[0]
        p1.alignment = WD_ALIGN_PARAGRAPH.CENTER
        run1 = p1.add_run(k)
        set_run_font(run1, '黑体', 14, bold=True)
        p2 = cells[1].paragraphs[0]
        run2 = p2.add_run(v)
        set_run_font(run2, '宋体', 12)

    add_page_break(doc)

    # ============ 摘要 ============
    add_heading(doc, '摘　要', level=1)
    add_placeholder(doc, '（字数 300～500 字。内容要点：① 本课程设计所基于的"智慧教学平台"项目背景与总体目标；'
                        '② 本人负责模块的业务定位与要解决的核心问题；③ 主要技术方案（数据库设计、接口设计、AI 集成等）；'
                        '④ 实现的主要功能与测试结论；⑤ 总结一句本人在团队中的贡献。摘要下方列 3～5 个关键词，'
                        '用分号分隔，例如：智慧教学；RuoYi-AI；【模块关键词】；Spring Boot；大语言模型。')
    add_para(doc, '关键词：', font='黑体', size=12, bold=True,
             first_line_indent=True)
    add_placeholder(doc, '【关键词1】；【关键词2】；【关键词3】；【关键词4】；【关键词5】')

    add_page_break(doc)

    # ============ 目录 ============
    add_heading(doc, '目　录', level=1)
    add_toc(doc)

    add_page_break(doc)

    # ============ 第一章 项目概述（全体必写完整） ============
    add_heading(doc, '第一章　项目概述', level=1)
    add_para(doc, '【说明：本章及第二、三章属于"整体架构"内容，无论本人负责哪个模块，'
                  '均需独立完整撰写，不得缺省。请结合设计方案书 v2 与代码实际状态撰写。】',
             font='仿宋', size=10.5, color=RGBColor(192, 0, 0))

    add_heading(doc, '1.1 项目背景与意义', level=2)
    add_placeholder(doc, '介绍智慧教学平台产生的行业背景（教育数字化转型、AI 赋能教学等），'
                         '阐述本项目基于 RuoYi-AI 二次开发智慧教学模块的现实意义。')

    add_heading(doc, '1.2 项目目标', level=2)
    add_placeholder(doc, '列出本项目要达成的总体目标，例如：构建覆盖"课程—学生—教师—作业—评估"全链路的智慧教学模块，'
                         '集成大语言模型实现自动批改、个性化学习路径推荐、行为分析、评估报告等功能。')

    add_heading(doc, '1.3 项目整体技术栈', level=2)
    add_table(doc,
              ['层次', '技术选型', '版本 / 说明'],
              [
                  ['后端框架', 'Spring Boot 3.x + RuoYi-Cloud', 'JDK 17+'],
                  ['ORM', 'MyBatis-Plus', '多租户 / 软删除 / 审计字段自动填充'],
                  ['数据库', 'MySQL 8.0+', 'JSON 字段、联合唯一索引'],
                  ['缓存', 'Redis 6+', '会话、限流、行为汇总'],
                  ['AI 服务', 'DeepSeek / OpenAI 兼容协议', '通过 ThirdPartyAiServiceAdapter 调用'],
                  ['向量库 / 图谱', 'Milvus 或 PgVector / Neo4j 5+', '知识库 RAG、知识图谱'],
                  ['前端', 'Vue 3 + Vben Admin (web-antd)', '调用 /teaching/* 接口'],
                  ['构建', 'Maven 3.8+ / pnpm', '-'],
              ])

    add_heading(doc, '1.4 系统总体架构', level=2)
    add_placeholder(doc, '绘制并说明系统总体架构图，建议包含：前端层（web-antd / teaching 视图）→'
                         '网关层 → 后端模块层（ruoyi-edu / ruoyi-chat / ruoyi-graph / ruoyi-system）→'
                         '数据层（MySQL / Redis / 向量库 / Neo4j）→ AI 服务层（DeepSeek）。'
                         '截图贴于此节，并对各层职责做文字说明。')

    add_heading(doc, '1.5 项目模块划分', level=2)
    add_placeholder(doc, '说明本项目按业务划分为以下模块，并指明本人在团队中负责的模块。')
    add_table(doc,
              ['编号', '模块名称', '主表', '说明'],
              [
                  ['3.1', '课程管理', 'edu_course', '核心主表'],
                  ['3.2', '学生管理', 'edu_student', '基础数据'],
                  ['3.3', '教师管理', 'edu_teacher', '基础数据'],
                  ['3.5', '选课管理', 'edu_student_course', '基础数据'],
                  ['4.1', '学生考勤管理', 'edu_attendance', '手工录入 + 统计'],
                  ['4.2', '知识库管理', 'edu_knowledge_base / document / chunk', 'RAG 基础'],
                  ['4.3', '知识图谱', 'edu_knowledge_graph（绑定 ruoyi-graph）', '复用已有图谱模块'],
                  ['4.4', '作业智能批改', 'edu_homework / submission / grading', 'AI 批改'],
                  ['4.5', '学生行为分析', 'edu_learning_behavior / edu_behavior_daily', '埋点 + 汇总'],
                  ['4.6', '学生评估报告', 'edu_assessment_report', '汇总 + LLM 总结'],
                  ['4.7', '学生成绩管理', 'edu_grade', '自动计算公式可配置'],
              ])
    add_placeholder(doc, '【本人在团队中负责：________ 模块；共同协作人：________。】')

    add_page_break(doc)

    # ============ 第二章 需求分析（全体必写完整） ============
    add_heading(doc, '第二章　需求分析', level=1)

    add_heading(doc, '2.1 功能需求', level=2)
    add_placeholder(doc, '从用户视角概述智慧教学平台需要提供的全部功能（不限于本人负责模块）。'
                         '可按"教师端 / 学生端 / 管理端"三类角色组织。')

    add_heading(doc, '2.2 非功能需求', level=2)
    add_table(doc,
              ['类别', '要求'],
              [
                  ['性能', '行为流水高频写入；列表接口支持分页与模糊查询；AI 调用 30s 超时'],
                  ['安全', 'API Key 不可硬编码；Sa-Token 权限控制；文件上传校验 MIME 与大小'],
                  ['可维护', '统一命名空间 /teaching/*；统一审计字段；多租户隔离'],
                  ['可扩展', '节次、行为类型等通过字典维护；评分权重通过 sys_config 配置'],
              ])

    add_heading(doc, '2.3 用户角色分析', level=2)
    add_placeholder(doc, '描述系统涉及的主要角色：超级管理员、教务员、教师、班长、学生、'
                         'AI 服务调用方（系统内部），以及各自的权限边界。')

    add_heading(doc, '2.4 本人负责模块的需求详述', level=2)
    add_placeholder(doc, '【仅填写本人负责模块】给出该模块的：① 业务规则（如"一条记录 = 一个学生一节课的考勤"）；'
                         '② 涉及的状态枚举（如 0 正常 1 迟到 2 请假 3 旷课 4 早退）；'
                         '③ 输入输出约束；④ 与其他模块的依赖关系。')

    add_page_break(doc)

    # ============ 第三章 系统总体设计（全体必写完整） ============
    add_heading(doc, '第三章　系统总体设计', level=1)

    add_heading(doc, '3.1 命名空间与目录约定', level=2)
    add_placeholder(doc, '说明本项目所有新增接口统一使用 /teaching/* 前缀（与前端对齐），'
                         '后端包名为 org.ruoyi.education，分层为 controller / service / mapper / domain / bo / vo。'
                         '旧 /education/* 路径保留 6 个月作兼容，标注 @Deprecated。')

    add_heading(doc, '3.2 模块依赖关系', level=2)
    add_placeholder(doc, '依据设计方案书 2.2 节，绘制模块依赖关系图（edu_course 为核心主表，'
                         '知识库、知识图谱、作业、选课、考勤、成绩、行为、学习路径、评估报告均直接或间接依赖之）。'
                         '贴图并文字解释。')

    add_heading(doc, '3.3 数据库总体设计', level=2)
    add_placeholder(doc, '概述本项目新增 19 张数据表的总体分布、表间关系、字段命名规范'
                         '（主键 id、外键 {entity}_id、时间 {action}_time、布尔 is_xxx、状态 status、'
                         'JSON 字段、审计字段、tenant_id、is_deleted 软删除）。')
    add_table(doc,
              ['命名类型', '规则', '示例'],
              [
                  ['主键', 'id BIGINT AUTO_INCREMENT', 'id'],
                  ['外键', '{entity}_id', 'student_id, course_id'],
                  ['时间', '{action}_time DATETIME', 'create_time, submit_time'],
                  ['布尔', 'is_{xxx} TINYINT(1)', 'is_deleted, is_late'],
                  ['状态', 'status TINYINT + 字典', 'status'],
                  ['JSON', '类型 JSON', 'ai_rubric, ai_outline'],
                  ['审计', 'create_dept/by/time + update_by/time', '-'],
                  ['多租户', 'tenant_id BIGINT', '-'],
                  ['软删除', 'is_deleted TINYINT(1) DEFAULT 0', '-'],
              ])

    add_heading(doc, '3.4 API 路由总体设计', level=2)
    add_placeholder(doc, '说明本项目按资源分组共 15 个前缀、约 80 个端点（参考设计方案书第七部分 API 路由总表）。'
                         '可贴一张路由总览表，并对本人负责模块做重点说明。')

    add_heading(doc, '3.5 AI 服务统一架构', level=2)
    add_placeholder(doc, '说明 ThirdPartyAiServiceAdapter 改造后的统一架构：'
                         '① 从 sys_config 读取 api-key / model / host，禁止硬编码；'
                         '② 重试、超时（默认 30s）、Redis 限流；'
                         '③ 提供 chatSync / chatAsync 两套接口；'
                         '④ 所有 Prompt 集中到 EduAiPromptTemplate 管理。')

    add_page_break(doc)

    # ============ 第四章 本人负责模块详细设计（核心，学生填写） ============
    add_heading(doc, '第四章　本人负责模块详细设计', level=1)
    add_para(doc, '【说明：本章是本人课程设计报告的核心，仅撰写本人负责的模块。'
                  '若一人负责多个子模块，请按 4.1、4.2 …… 分别撰写。]'
                  '【请将下方"4.1 XX模块"标题改为你负责的模块名称，如"4.1 学生考勤管理模块设计"。'
                  '其他无关模块无需保留。】',
             font='仿宋', size=10.5, color=RGBColor(192, 0, 0))

    add_heading(doc, '4.1 【模块名】模块设计', level=2)

    add_heading(doc, '4.1.1 业务规则', level=3)
    add_placeholder(doc, '【参考设计方案书对应小节"业务规则"填写，例：教师/班长按"课程 + 日期 + 节次"录入考勤；'
                         '状态 0 正常 1 迟到 2 请假 3 旷课 4 早退；支持批量录入；自动统计出勤率/迟到率/旷课率。】')

    add_heading(doc, '4.1.2 数据库表设计', level=3)
    add_placeholder(doc, '列出本模块涉及表的字段清单（字段名 / 类型 / 长度 / 是否非空 / 默认值 / 业务含义 / 关联表 / 字典），'
                         '并贴出 CREATE TABLE SQL。下方表格为字段说明示例（请按实际填写）。')
    add_table(doc,
              ['字段名', '类型', '非空', '默认', '业务含义 / 关联 / 字典'],
              [
                  ['id', 'BIGINT', '是', 'AUTO_INCREMENT', '主键'],
                  ['course_id', 'BIGINT', '是', '-', '外键 edu_course.id'],
                  ['', '', '', '', ''],
                  ['', '', '', '', ''],
                  ['', '', '', '', ''],
              ])
    add_code_block(doc, '-- 在此粘贴本模块 CREATE TABLE SQL，并保留索引与注释')

    add_heading(doc, '4.1.3 实体（Entity）设计', level=3)
    add_placeholder(doc, '贴出本模块 Entity 类的核心代码，并说明继承自 TenantEntity 后自动获得的字段。')
    add_code_block(doc,
                   'package org.ruoyi.education.domain;\n\n'
                   '// 在此粘贴本模块 Entity 类源码（保留 JavaDoc 与字段注释）')

    add_heading(doc, '4.1.4 业务对象（BO）设计', level=3)
    add_placeholder(doc, '说明本模块的入参 BO（含校验注解 @NotBlank / @NotNull / @Min / @Max / @Valid）；'
                         '若涉及批量或嵌套结构，必须给出完整类定义。粘贴核心 BO 代码：')
    add_code_block(doc,
                   'package org.ruoyi.education.domain.bo;\n\n'
                   '// 在此粘贴本模块 BO 源码（含校验注解与注释）')

    add_heading(doc, '4.1.5 视图对象（VO）设计', level=3)
    add_placeholder(doc, '说明 VO 携带的关联字段（如 teacherName）、字典翻译、统计字段。粘贴核心 VO 代码：')
    add_code_block(doc,
                   'package org.ruoyi.education.domain.vo;\n\n'
                   '// 在此粘贴本模块 VO 源码')

    add_heading(doc, '4.1.6 接口（Controller）设计', level=3)
    add_placeholder(doc, '列出本模块全部接口的方法 / 路径 / 入参 / 权限码。')
    add_table(doc,
              ['Method', 'Path', '入参', '权限码'],
              [
                  ['GET', '/teaching/...', '...', 'edu:xxx:list'],
                  ['', '', '', ''],
                  ['', '', '', ''],
              ])

    add_heading(doc, '4.1.7 服务层（Service）设计', level=3)
    add_placeholder(doc, '说明 Service 接口与实现类的职责划分，列出主要业务方法（如批量录入、统计、AI 调用）。'
                         '若涉及复杂算法（如出勤率计算、活跃度评分、成绩自动计算公式），在此给出公式与代码片段。')

    add_heading(doc, '4.1.8 AI 集成方案（如涉及）', level=3)
    add_placeholder(doc, '若本模块需要 AI（如作业批改、评估报告、行为评语、知识图谱抽取），请说明：'
                         '① 调用的 Prompt 模板（写入 EduAiPromptTemplate）；'
                         '② 输入上下文构造；③ 输出解析方式；④ 异常与降级策略。')

    add_heading(doc, '4.1.9 与其他模块的关系', level=3)
    add_placeholder(doc, '说明本模块依赖上游哪些表（如 edu_course、edu_student），'
                         '以及下游哪些模块会消费本模块的数据（如评估报告会汇总考勤、成绩、行为）。')

    add_page_break(doc)

    # ============ 第五章 本人负责模块实现 ============
    add_heading(doc, '第五章　本人负责模块实现', level=1)

    add_heading(doc, '5.1 开发与运行环境', level=2)
    add_table(doc,
              ['项', '内容'],
              [
                  ['操作系统', 'Windows 11 / Linux'],
                  ['JDK', '17+'],
                  ['Maven', '3.8+'],
                  ['MySQL', '8.0+'],
                  ['Redis', '6+'],
                  ['IDE', 'IntelliJ IDEA'],
                  ['前端', 'Node.js 18+ / pnpm'],
              ])

    add_heading(doc, '5.2 核心代码实现', level=2)
    add_placeholder(doc, '按"Controller → Service → Mapper"顺序贴出本模块的核心实现代码，'
                         '每段代码前用一句话说明其作用。建议每段不超过 40 行，过长的代码放到附录。')
    add_code_block(doc, '// Controller 核心方法')
    add_code_block(doc, '// Service 核心方法（含事务、AI 调用、批量插入等）')
    add_code_block(doc, '// Mapper / Mapper XML 关键 SQL')

    add_heading(doc, '5.3 关键技术点', level=2)
    add_placeholder(doc, '列举实现过程中用到的关键技术，如：'
                         'MyBatis-Plus 批量插入、自定义 SQL 统计、Redis 限流、'
                         '@Async 异步 AI 调用、字典翻译、多租户隔离、Sa-Token 权限注解等。')

    add_heading(doc, '5.4 难点与解决方案', level=2)
    add_placeholder(doc, '记录开发中遇到的 2～3 个难点及解决过程，例如：'
                         '① 联合唯一索引冲突（重复录入）→ 通过 ON DUPLICATE KEY UPDATE 或先查后插解决；'
                         '② AI 返回 JSON 不稳定 → 增加 schema 校验与重试；'
                         '③ 高频埋点写入性能 → 引入异步队列 / 批量入库。')

    add_page_break(doc)

    # ============ 第六章 测试 ============
    add_heading(doc, '第六章　本人负责模块测试', level=1)

    add_heading(doc, '6.1 测试环境与工具', level=2)
    add_placeholder(doc, '说明测试环境（数据库版本、Redis、Mock AI 服务）、'
                         '测试工具（Postman / Apifox / JUnit / Swagger）。')

    add_heading(doc, '6.2 功能测试用例', level=2)
    add_table(doc,
              ['用例编号', '用例描述', '前置条件', '操作步骤', '预期结果', '实际结果'],
              [
                  ['TC-01', '', '', '', '', ''],
                  ['TC-02', '', '', '', '', ''],
                  ['TC-03', '', '', '', '', ''],
                  ['TC-04', '', '', '', '', ''],
              ])

    add_heading(doc, '6.3 接口测试', level=2)
    add_placeholder(doc, '列出关键接口的请求 / 响应示例（含正常与异常分支，如参数校验失败 400、'
                         '权限不足 403、AI 调用超时 504），可贴 Postman 截图。')

    add_heading(doc, '6.4 测试结论', level=2)
    add_placeholder(doc, '汇总测试通过情况，分析未通过项的原因与处理方式。')

    add_page_break(doc)

    # ============ 第七章 团队协作 ============
    add_heading(doc, '第七章　团队协作与版本管理', level=1)

    add_heading(doc, '7.1 团队分工', level=2)
    add_table(doc,
              ['姓名 / 学号', '负责模块', '主要产出'],
              [
                  ['', '', ''],
                  ['', '', ''],
                  ['', '', ''],
              ])

    add_heading(doc, '7.2 Git 协作流程', level=2)
    add_placeholder(doc, '简述本组的分支策略（master / dev / feature-xxx）、提交规范、Code Review 流程、'
                         '冲突解决方式。可贴关键 commit 截图。')

    add_heading(doc, '7.3 本人贡献说明', level=2)
    add_placeholder(doc, '客观说明本人在本课程设计中的具体贡献（提交的 commit 数、独立完成的功能、'
                         '参与的联调、编写的文档等）。')

    add_page_break(doc)

    # ============ 第八章 总结 ============
    add_heading(doc, '第八章　总结与展望', level=1)

    add_heading(doc, '8.1 工作总结', level=2)
    add_placeholder(doc, '回顾本人负责模块从需求 → 设计 → 实现 → 测试的完整过程，'
                         '量化产出（多少张表、多少个接口、多少行代码、多少个测试用例）。')

    add_heading(doc, '8.2 收获与体会', level=2)
    add_placeholder(doc, '从技术能力（Spring Boot、MyBatis-Plus、AI 集成、数据库设计）与'
                         '工程素养（命名规范、代码复用、版本管理）两方面总结收获。')

    add_heading(doc, '8.3 不足与改进方向', level=2)
    add_placeholder(doc, '客观指出本人模块的不足（如测试覆盖率、性能、AI 准确率、UI 体验等），'
                         '并给出后续改进方向。')

    add_page_break(doc)

    # ============ 参考文献 ============
    add_heading(doc, '参考文献', level=1)
    add_placeholder(doc, '按 GB/T 7714 格式列出 5～10 条参考文献，包括：'
                         '设计方案书 v2、RuoYi 官方文档、Spring Boot / MyBatis-Plus 官方文档、'
                         'DeepSeek / OpenAI API 文档、相关论文或教材等。示例：')
    add_para(doc, '[1] 项目组. 智慧教学模块功能设计方案书 v2[R]. 2026.', first_line_indent=False)
    add_para(doc, '[2] RuoYi 官方文档[EB/OL]. https://...', first_line_indent=False)
    add_para(doc, '[3] 【其他文献，按引用顺序编号】', first_line_indent=False)

    add_page_break(doc)

    # ============ 附录 ============
    add_heading(doc, '附录', level=1)

    add_heading(doc, '附录 A　核心源代码清单', level=2)
    add_placeholder(doc, '列出本人编写的核心源码文件清单（路径 + 行数 + 说明），'
                         '过长的源码可只贴核心方法并注明完整文件路径。')

    add_heading(doc, '附录 B　运行截图', level=2)
    add_placeholder(doc, '贴出本人模块的关键运行截图（建表结果、接口调用结果、前端页面等），'
                         '每张截图配一句图注。')

    add_heading(doc, '附录 C　数据库初始化数据', level=2)
    add_placeholder(doc, '贴出本人模块涉及表的 INSERT 示例数据（用于演示与测试）。')

    # 文末说明
    add_para(doc, '', first_line_indent=False)
    add_para(doc, '— 报告模板结束 —', font='黑体', size=12, bold=True,
             align=WD_ALIGN_PARAGRAPH.CENTER, first_line_indent=False)

    out_path = r'D:\project\ruoyi-ai\智慧教学平台_课程设计实践报告_模板.docx'
    doc.save(out_path)
    print(f'OK -> {out_path}')


if __name__ == '__main__':
    build()