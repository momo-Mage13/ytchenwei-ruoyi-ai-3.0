# -*- coding: utf-8 -*-
"""P6 教师端页面 API 走查：teacher01 登录后逐一调用10个页面的数据端点"""
import json
import urllib.request

BASE = "http://127.0.0.1:6039"
results = []


def call(method, path, token=None, data=None, raw=False):
    url = BASE + path
    body = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(url, data=body, method=method)
    req.add_header("Content-Type", "application/json")
    req.add_header("clientid", "web")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=60) as resp:
            content = resp.read()
            if raw:
                return resp.status, content
            return resp.status, json.loads(content)
    except urllib.error.HTTPError as e:
        content = e.read()
        try:
            return e.code, json.loads(content)
        except Exception:
            return e.code, content[:200]


def check(name, cond, detail=""):
    results.append((name, "PASS" if cond else "FAIL", detail))
    print(("PASS" if cond else "FAIL") + f"  {name}  {detail}")


# 登录
st, login = call("POST", "/auth/login", data={
    "username": "teacher01", "password": "admin123",
    "clientId": "web", "grantType": "password", "tenantId": "000000",
})
tok = login.get("data", {}).get("access_token", "")
check("teacher01 登录", st == 200 and bool(tok), "")

# 1 课程/学生页（/edu/*）
st, r = call("GET", "/edu/course/list?pageNum=1&pageSize=10", tok)
rows = r.get("rows", []) if isinstance(r, dict) else []
check("课程列表(/edu/course/list)", st == 200 and len(rows) >= 1, f"{len(rows)}门")
course_id = str(rows[0]["id"]) if rows else ""

st, r = call("GET", "/edu/student/list?pageNum=1&pageSize=10", tok)
srows = r.get("rows", []) if isinstance(r, dict) else []
check("学生列表(/edu/student/list)", st == 200, f"{len(srows)}人")

st, content = call("POST", "/edu/student/importTemplate", tok, raw=True)
check("学生导入模板下载", st == 200 and len(content) > 500, f"{len(content)}B")

# 2 知识点页
st, r = call("GET", f"/education/knowledgePoint/list?courseId={course_id}", tok)
kps = r.get("rows", []) if isinstance(r, dict) else []
check("知识点列表", st == 200 and len(kps) >= 10, f"{len(kps)}个")

# 3 题库页
st, r = call("GET", f"/education/question/list?pageNum=1&pageSize=20&courseId={course_id}", tok)
qrows = r.get("rows", []) if isinstance(r, dict) else []
check("题库列表", st == 200 and len(qrows) >= 10, f"{len(qrows)}题")
qid = next((str(q["id"]) for q in qrows if q.get("type") == 2), "")
if qid:
    st, r = call("GET", f"/education/judgeCase/list?bizType=3&bizId={qid}", tok)
    check("编程题用例(judgeCase bizType=3)", st == 200, f"{len(r.get('data', []))}用例")

# 4 作业管理页
st, r = call("GET", f"/education/homework/list?pageNum=1&pageSize=20&courseId={course_id}", tok)
hrows = r.get("rows", []) if isinstance(r, dict) else []
check("作业列表", st == 200 and len(hrows) >= 1, f"{len(hrows)}个")
hid = str(hrows[0]["id"]) if hrows else ""
st, r = call("GET", f"/education/homework/{hid}/submissions?pageNum=1&pageSize=10", tok)
check("作业提交列表(批阅中心数据源)", st == 200, f"total={r.get('total', '?')}")

# 5 实训管理页
st, r = call("GET", f"/education/training/list?pageNum=1&pageSize=20&courseId={course_id}", tok)
trows = r.get("rows", []) if isinstance(r, dict) else []
check("实训列表", st == 200 and len(trows) >= 1, f"{len(trows)}个")
tid = str(trows[0]["id"]) if trows else ""
st, r = call("GET", f"/education/training/{tid}/stages", tok)
stages = r.get("data", []) if isinstance(r, dict) else []
check("实训关卡列表", st == 200 and len(stages) >= 3, f"{len(stages)}关")
if stages:
    sid = str(stages[0]["id"])
    st, r = call("GET", f"/education/judgeCase/list?bizType=4&bizId={sid}", tok)
    check("关卡用例(judgeCase bizType=4)", st == 200, f"{len(r.get('data', []))}用例")
st, r = call("GET", f"/education/training/{tid}/submissions?pageNum=1&pageSize=10", tok)
check("实训提交列表(批阅中心数据源)", st == 200, f"total={r.get('total', '?')}")

# 6 学情分析页
st, r = call("GET", f"/education/analytics/classOverview?courseId={course_id}", tok)
check("学情总览", st == 200 and "studentCount" in json.dumps(r), "")
st, r = call("GET", f"/education/analytics/knowledgeMastery?courseId={course_id}", tok)
check("知识点掌握度", st == 200, f"{len(r.get('data', []))}项")
st, r = call("GET", f"/education/analytics/trend?courseId={course_id}&days=14", tok)
check("提交趋势", st == 200, f"{len(r.get('data', []))}天")

# 7 成绩册页
st, r = call("GET", f"/education/gradebook/view?courseId={course_id}", tok)
grows = r.get("data", {}).get("rows", [])
check("成绩册视图", st == 200 and len(grows) >= 1, f"{len(grows)}名学生")
st, r = call("GET", f"/education/gradebook/trainingView?courseId={course_id}", tok)
check("按实训视图", st == 200, f"{len(r.get('data', {}).get('trainings', []))}个实训")
st, content = call("POST", f"/education/gradebook/export?courseId={course_id}", tok, raw=True)
check("成绩册Excel导出", st == 200 and len(content) > 1000, f"{len(content)}B")

# 8 学生导入(空Excel等效：直接验证权限可达——用错误格式应返回业务错误而非401/403)
boundary = "----P6BOUNDARY"
xlsx_head = bytes.fromhex("504b0304") + b"\x00" * 50
body = (
    f"--{boundary}\r\nContent-Disposition: form-data; name=\"file\"; "
    f"filename=\"t.xlsx\"\r\nContent-Type: application/octet-stream\r\n\r\n"
).encode() + xlsx_head + f"\r\n--{boundary}--\r\n".encode()
req = urllib.request.Request(BASE + "/edu/student/import", data=body, method="POST")
req.add_header("Content-Type", f"multipart/form-data; boundary={boundary}")
req.add_header("clientid", "web")
req.add_header("Authorization", "Bearer " + tok)
try:
    with urllib.request.urlopen(req, timeout=60) as resp:
        r = json.loads(resp.read())
        check("学生导入接口可达(坏文件给业务提示)", resp.status == 200 and r.get("code") == 500, str(r.get("msg", ""))[:60])
except urllib.error.HTTPError as e:
    r = json.loads(e.read())
    check("学生导入接口可达(坏文件给业务提示)", e.code in (200, 500) and r.get("code") == 500, str(r.get("msg", ""))[:60])

# 9 AI大纲（course-modal：仅课程名称即可生成）
st, r = call("POST", "/edu/course/generateOutline", tok, data={"courseName": "C语言程序设计", "courseIntro": ""})
ok = st == 200 and r.get("code") == 200 and isinstance(r.get("data"), str) and len(r.get("data", "")) > 50
check("AI生成课程大纲(教师课程弹窗)", ok, str(r.get("data", ""))[:40])

fails = [x for x in results if x[1] == "FAIL"]
print(f"\n=== {len(results) - len(fails)}/{len(results)} PASS ===")
if fails:
    print("FAILED:", [f[0] for f in fails])
