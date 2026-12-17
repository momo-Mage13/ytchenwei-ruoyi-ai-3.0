# -*- coding: utf-8 -*-
"""P4 活动层端到端验证：作业/实训闯关/练习/批阅 全链路"""
import json
import urllib.request

BASE = "http://127.0.0.1:6039"
COURSE = 9200000000000002001
HOMEWORK = 9200000000000006001
TRAINING = 9200000000000007001
STAGE1 = 9200000000000007101
STAGE2 = 9200000000000007102
STAGE3 = 9200000000000007103
Q_CHOICE = 9200000000000004001
Q_CODE = 9200000000000004011

PASS = FAIL = 0


def check(name, cond, detail=""):
    global PASS, FAIL
    if cond:
        PASS += 1
        print(f"[PASS] {name}")
    else:
        FAIL += 1
        print(f"[FAIL] {name} :: {detail}")


def call(method, path, token=None, body=None):
    req = urllib.request.Request(BASE + path, method=method)
    req.add_header("clientid", "web")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    data = None
    if body is not None:
        req.add_header("Content-Type", "application/json; charset=utf-8")
        data = json.dumps(body).encode("utf-8")
    try:
        with urllib.request.urlopen(req, data=data, timeout=180) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        try:
            return json.loads(e.read().decode("utf-8"))
        except Exception:
            return {"code": -1, "msg": str(e)}


def login(user):
    r = call("POST", "/auth/login", body={
        "username": user, "password": "admin123", "clientId": "web",
        "grantType": "password", "tenantId": "000000"})
    assert r["code"] == 200, f"login {user} failed: {r}"
    return r["data"]["access_token"]


def get_json(text):
    return json.loads(text) if text else {}


s = login("student01")
t = login("teacher01")
print("== 登录 OK ==")

# ---------- 作业 ----------
r = call("GET", "/education/homework/my/list", s)
hw = (r.get("data") or [{}])[0]
check("作业myList含九九乘法表", r["code"] == 200 and str(hw.get("id")) == str(HOMEWORK) and hw.get("submitted") is False, json.dumps(r, ensure_ascii=False)[:300])

wrong_code = "#include <stdio.h>\nint main()\n{\n    int i, j;\n    for (i = 1; i <= 9; i++)\n    {\n        for (j = 1; j <= i; j++)\n        {\n            printf(\"%dx%d=%d \", j, i, i * j)  /* 缺分号 */\n        }\n        printf(\"\\n\")\n    }\n    return 0;\n}\n"
r = call("POST", "/education/homework/submit", s, {
    "courseId": COURSE, "bizType": 2, "bizId": HOMEWORK, "code": wrong_code})
d = r.get("data") or {}
check("错误代码: 编译失败日志", r["code"] == 200 and d.get("objectiveScore") == 0
      and "error" in (d.get("compileLog") or "").lower(), (d.get("compileLog") or "")[:200])

right_code = "#include <stdio.h>\nint main()\n{\n    int i, j;\n    for (i = 1; i <= 9; i++)\n    {\n        for (j = 1; j <= i; j++)\n        {\n            printf(\"%dx%d=%d\", j, i, i * j);\n            if (j < i) printf(\" \");\n        }\n        printf(\"\\n\");\n    }\n    return 0;\n}\n"
r = call("POST", "/education/homework/submit", s, {
    "courseId": COURSE, "bizType": 2, "bizId": HOMEWORK, "code": right_code})
d = r.get("data") or {}
judge = get_json(d.get("judgeJson") or "{}")
check("正确代码: 用例全过客观分100", r["code"] == 200 and float(d.get("objectiveScore") or -1) == 100.0
      and judge.get("cases") and judge["cases"][0].get("passed") is True, json.dumps(d, ensure_ascii=False)[:300])
check("正确代码: AI评分与综合分", d.get("aiScore") is not None and d.get("finalScore") is not None,
      f"ai={d.get('aiScore')} final={d.get('finalScore')}")
check("判分JSON不含期望输出", "expected" not in (d.get("judgeJson") or ""), d.get("judgeJson")[:150])

r = call("GET", f"/education/homework/my/submissions/{HOMEWORK}", s)
check("我的作业提交记录2条", r["code"] == 200 and len(r.get("data") or []) == 2, str(r)[:200])

# ---------- 实训 ----------
r = call("GET", "/education/training/my/list", s)
tr = (r.get("data") or [{}])[0]
check("实训myList进度0%", r["code"] == 200 and int(tr.get("stageCount") or 0) == 3 and int(tr.get("passedCount") or -1) == 0, str(tr)[:300])

r = call("GET", f"/education/training/my/{TRAINING}/workbench", s)
wb = r.get("data") or {}
stages = wb.get("stages") or []
check("工作台3关卡+闯关锁定", len(stages) == 3 and stages[0].get("locked") is False
      and stages[1].get("locked") is True and stages[2].get("locked") is True, str(stages)[:300])
check("工作台含任务书指导书", "实训" in (wb.get("training") or {}).get("taskBook", "")
      and bool((wb.get("training") or {}).get("guideBook")), str(wb.get("training"))[:150])
check("工作台用例仅名称", stages[0].get("caseNames") == ["选择退出", "选择其他"], str(stages[0].get("caseNames")))

stage1_code = "#include <stdio.h>\nint main()\n{\n    int choice;\n    printf(\"=== Student Score System ===\\n\");\n    printf(\"1.Add 2.List 0.Exit\\n\");\n    scanf(\"%d\", &choice);\n    if (choice == 0) printf(\"Bye\");\n    else printf(\"Menu shown\");\n    return 0;\n}\n"
r = call("POST", "/education/training/my/run", s, {"stageId": STAGE1, "code": stage1_code, "stdin": "0"})
d = r.get("data") or {}
check("自定义运行stdout含菜单与Bye", r["code"] == 200 and d.get("compileSuccess") is True
      and "Bye" in (d.get("stdout") or ""), str(d)[:300])

r = call("POST", "/education/training/my/submit", s, {
    "courseId": COURSE, "bizType": 4, "bizId": STAGE1, "code": stage1_code})
d = r.get("data") or {}
check("第1关提交通过", r["code"] == 200 and float(d.get("objectiveScore") or -1) == 100.0
      and (d.get("finalScore") or 0) >= 60, json.dumps(d, ensure_ascii=False)[:250])

r = call("GET", f"/education/training/my/{TRAINING}/workbench", s)
stages = (r.get("data") or {}).get("stages") or []
check("通关后第2关解锁", stages[1].get("locked") is False and stages[0].get("passed") is True
      and stages[2].get("locked") is True, str([s2.get("locked") for s2 in stages]))

r = call("POST", "/education/training/my/submit", s, {
    "courseId": COURSE, "bizType": 4, "bizId": STAGE3, "code": stage1_code})
check("闯关模式拦截跳关", r["code"] != 200 and "闯关" in (r.get("msg") or ""), str(r)[:200])

# ---------- 练习 ----------
r = call("GET", "/education/exercise/practice/list?courseId=" + str(COURSE), s)
qs = r.get("data") or []
check("练习14题且无答案", r["code"] == 200 and len(qs) == 14 and all(q.get("answer") is None for q in qs), str(len(qs)))

r = call("POST", "/education/exercise/answer", s, {"questionId": Q_CHOICE, "answer": "C"})
d = r.get("data") or {}
check("单选作答判对", r["code"] == 200 and d.get("correct") is True and d.get("answer") == "C", str(d)[:200])

sum_code = "#include <stdio.h>\nint main()\n{\n    int a, b;\n    scanf(\"%d %d\", &a, &b);\n    printf(\"%d\", a + b);\n    return 0;\n}\n"
r = call("POST", "/education/exercise/submit", s, {
    "courseId": COURSE, "bizType": 3, "bizId": Q_CODE, "code": sum_code})
d = r.get("data") or {}
check("编程题提交客观分100", r["code"] == 200 and float(d.get("objectiveScore") or -1) == 100.0, json.dumps(d, ensure_ascii=False)[:250])

r = call("GET", "/education/exercise/my/stats", s)
d = r.get("data") or {}
check("练习统计", r["code"] == 200 and int(d.get("choiceAnswers") or 0) == 1 and int(d.get("codeSubmissions") or 0) == 1, str(d))

# ---------- 教师批阅 ----------
r = call("GET", "/education/homework/" + str(HOMEWORK) + "/submissions?pageNum=1&pageSize=10", t)
rows = r.get("rows") or []
check("教师查作业提交(含姓名)", r["code"] == 200 and len(rows) == 2
      and any(x.get("userName") == "张小明" for x in rows), str(rows)[:300])
sub_id = rows[0].get("id") if rows else None

r = call("POST", "/education/homework/review", t, {"submissionId": sub_id, "score": 92, "comment": "双重循环控制规范，注意行末空格处理，总体优秀。"})
check("教师批阅提交", r["code"] == 200, str(r)[:200])

r = call("GET", "/education/training/" + str(TRAINING) + "/submissions?pageNum=1&pageSize=10", t)
rows = r.get("rows") or []
check("教师查实训提交", r["code"] == 200 and len(rows) == 1 and (rows[0].get("bizName") or "").startswith("第1关"), str(rows)[:300])

r = call("GET", "/education/knowledgePoint/all?courseId=" + str(COURSE), s)
check("学生可读知识点", r["code"] == 200 and len(r.get("data") or []) == 12, str(r)[:150])

print(f"\n===== RESULT: PASS={PASS} FAIL={FAIL} =====")
