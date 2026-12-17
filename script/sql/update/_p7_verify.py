# -*- coding: utf-8 -*-
"""P7 学生端全流程走查：模拟8个页面的真实调用序列（验收主线）"""
import json
import time
import urllib.request

BASE = "http://127.0.0.1:6039"
results = []


def call(method, path, token=None, data=None):
    body = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(BASE + path, data=body, method=method)
    req.add_header("Content-Type", "application/json")
    req.add_header("clientid", "web")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=180) as resp:
            return resp.status, json.loads(resp.read())
    except urllib.error.HTTPError as e:
        try:
            return e.code, json.loads(e.read())
        except Exception:
            return e.code, {}


def check(name, cond, detail=""):
    results.append((name, bool(cond), str(detail)))
    print(("PASS" if cond else "FAIL") + f"  {name}  {detail}")


st, lg = call("POST", "/auth/login", data={
    "username": "student01", "password": "admin123",
    "clientId": "web", "grantType": "password", "tenantId": "000000",
})
tok = lg.get("data", {}).get("access_token", "")
check("student01 登录", bool(tok), "")

# ===== 1 学习首页数据 =====
st, ts = call("GET", "/education/training/my/list", tok)
tr_list = ts.get("data", [])
check("首页-实训列表", len(tr_list) >= 1, f"{len(tr_list)}个")
course_id = str(tr_list[0]["courseId"])
training_id = str(tr_list[0]["id"])
st, pf = call("GET", "/education/analytics/my", tok)
check("首页-成长统计", st == 200 and "totalSubmissions" in pf.get("data", {}), "")
st, rc = call("GET", "/education/recommendation/my", tok)
check("首页-推荐流", st == 200 and "items" in rc.get("data", {}), "")

# ===== 2 工作台 =====
st, wb = call("GET", f"/education/training/my/{training_id}/workbench", tok)
wbd = wb.get("data", {})
stages = wbd.get("stages", [])
check("工作台-任务书+关卡", bool(wbd.get("training", {}).get("taskBook")) and len(stages) >= 3, f"{len(stages)}关")
# 固定挑战第2关（成绩录入与统计，与下方提交代码匹配）；未解锁时退回首个可挑战关卡
stage2 = next((s for s in stages if not s.get("locked") and "成绩录入" in s.get("name", "")),
              next((s for s in stages if not s.get("locked")), stages[0]))
s2id = str(stage2["id"])
check("工作台-存在可挑战关卡", not stage2.get("locked"), stage2["name"])

# 自定义运行（正确代码）
code2 = (
    "#include <stdio.h>\n"
    "int main()\n{\n"
    "    int n, i, score, sum = 0;\n"
    "    scanf(\"%d\", &n);\n"
    "    for (i = 0; i < n; i++) { scanf(\"%d\", &score); sum += score; }\n"
    "    printf(\"sum=%d,avg=%.2f\", sum, n > 0 ? sum / (double)n : 0.0);\n"
    "    return 0;\n}\n"
)
st, rr = call("POST", "/education/training/my/run", tok, {"stageId": s2id, "code": code2, "stdin": "3\n80 90 70\n"})
run_ok = st == 200 and rr.get("code") == 200 and "sum=240" in str(rr.get("data", {}).get("stdout", ""))
check("工作台-自定义运行stdout", run_ok, str(rr.get("data", {}).get("stdout", ""))[:40])

# 提交判分（真实gcc+AI）
st, sub = call("POST", "/education/training/my/submit", tok, {
    "courseId": course_id, "bizType": 4, "bizId": s2id, "code": code2,
})
subd = sub.get("data", {}) if sub.get("code") == 200 else {}
check("工作台-提交判分综合分", sub.get("code") == 200 and subd.get("finalScore") is not None and float(subd["finalScore"]) >= 60,
      f"客观{subd.get('objectiveScore')} AI{subd.get('aiScore')} 综合{subd.get('finalScore')}")
check("工作台-AI评语返回", bool(subd.get("aiComment")), str(subd.get("aiComment", ""))[:50])
check("工作台-不泄露expected_output", "expected" not in json.dumps(subd, ensure_ascii=False).lower(), "")

# 提交历史
st, hist = call("GET", f"/education/training/my/submissions/{s2id}", tok)
check("工作台-提交历史", st == 200 and len(hist.get("data", [])) >= 1, f"{len(hist.get('data', []))}条")

# ===== 3 我的作业（九九乘法表）=====
st, hw = call("GET", "/education/homework/my/list", tok)
hw_list = hw.get("data", [])
check("我的作业-列表", len(hw_list) >= 1, f"{len(hw_list)}个")
hw1 = hw_list[0]
code_hw = (
    "#include <stdio.h>\n"
    "int main()\n{\n"
    "    int i, j;\n"
    "    for (i = 1; i <= 9; i++) {\n"
    "        for (j = 1; j <= i; j++)\n"
    "            printf(\"%s%dx%d=%d\", j > 1 ? \" \" : \"\", j, i, j * i);\n"
    "        printf(\"\\n\");\n"
    "    }\n"
    "    return 0;\n}\n"
)
st, hsub = call("POST", "/education/homework/submit", tok, {
    "courseId": str(hw1["courseId"]), "bizType": 2, "bizId": str(hw1["id"]), "code": code_hw,
})
hd = hsub.get("data", {}) if hsub.get("code") == 200 else {}
check("我的作业-提交判分", hsub.get("code") == 200 and hd.get("finalScore") is not None,
      f"综合{hd.get('finalScore')}")

# ===== 4 题库练习 =====
st, qs = call("GET", "/education/exercise/practice/list", tok)
q_list = qs.get("data", [])
choice = next((q for q in q_list if q["type"] == 1), None)
prog = next((q for q in q_list if q["type"] == 2), None)
st, ans = call("POST", "/education/exercise/answer", tok, {"questionId": str(choice["id"]), "answer": "A. 2abc"})
check("练习-单选即判", ans.get("code") == 200 and "correct" in ans.get("data", {}), str(ans.get("data", {}))[:60])
code_prog = (
    "#include <stdio.h>\n"
    "int main()\n{\n"
    "    int a, b;\n"
    "    scanf(\"%d %d\", &a, &b);\n"
    "    printf(\"%d\", a + b);\n"
    "    return 0;\n}\n"
)
st, psub = call("POST", "/education/exercise/submit", tok, {
    "courseId": str(prog["courseId"]), "bizType": 3, "bizId": str(prog["id"]), "code": code_prog,
})
pd = psub.get("data", {}) if psub.get("code") == 200 else {}
check("练习-编程题判分", psub.get("code") == 200 and pd.get("finalScore") is not None,
      f"综合{pd.get('finalScore')}")
st, stats = call("GET", "/education/exercise/my/stats", tok)
check("练习-我的统计", st == 200 and "choiceAnswers" in stats.get("data", {}), "")

# ===== 5 代码诊断 =====
code_diag = (
    "#include <stdio.h>\n"
    "int main()\n{\n"
    "    int a[10], n, i;\n"
    "    scanf(\"%d\", &n);\n"
    "    for (i = 0; i < n; i++)\n"
    "        scanf(\"%d\", a[i]);\n"
    "    printf(\"%d\", a[0]);\n"
    "    return 0;\n}\n"
)
st, diag = call("POST", "/education/diagnosis/submit", tok, {"courseId": course_id, "code": code_diag})
dd = diag.get("data", {}) if diag.get("code") == 200 else {}
jj = {}
try:
    jj = json.loads(dd.get("judgeJson") or "{}")
except Exception:
    pass
check("诊断-结构化结果", bool(jj.get("lineHints")) and bool(jj.get("suggestions")),
      f"{jj.get('errorType')} {len(jj.get('lineHints', []))}条行提示")

# ===== 6 学习计划（自动同步验证）=====
st, gen = call("POST", "/education/learningPath/generate", tok, {"courseId": course_id, "days": 7})
plan = gen.get("data", {}) if gen.get("code") == 200 else {}
check("计划-AI生成", bool(plan.get("steps")), f"{len(plan.get('steps', []))}步")
# 找一个已完成的练习步骤（上面已答对/已提交的题）验证懒同步
st, mine = call("GET", "/education/learningPath/my", tok)
plans = mine.get("data", [])
synced = 0
for p in plans:
    for s in p.get("steps", []):
        if s.get("status") == 1:
            synced += 1
check("计划-活动完成自动同步", synced >= 1, f"{synced}步已完成")
# autoSync步骤手动打卡应被拒绝
auto_step = next((s for p in plans for s in p.get("steps", []) if s.get("autoSync") == 1 and s.get("status") != 1), None)
if auto_step:
    st, ck = call("PUT", f"/education/learningPath/step/{auto_step['id']}/check", tok)
    check("计划-自动同步步骤拒绝手动打卡", ck.get("code") == 500, str(ck.get("msg", ""))[:40])

# ===== 7 成长档案 =====
st, my = call("GET", "/education/analytics/my", tok)
md = my.get("data", {})
check("档案-掌握度雷达数据", len(md.get("knowledgeMastery", [])) >= 10, f"{len(md.get('knowledgeMastery', []))}个知识点")

# ===== 8 答疑会话列表（页面数据源）=====
st, ss = call("GET", "/teaching/qa/session/list", tok)
check("答疑-会话列表可达", st == 200, "")

fails = [r for r in results if not r[1]]
print(f"\n=== {len(results) - len(fails)}/{len(results)} PASS ===")
for f in fails:
    print("FAILED:", f[0], f[2])
