# -*- coding: utf-8 -*-
"""P13 E2E：实训项目关联课程（list 过滤 / 新增 / 编辑换课程 / 学生 my/list 过滤）"""
import json, urllib.request, urllib.error

BASE = "http://127.0.0.1:6039"
COURSE = "9200000000000002001"

def call(method, path, token=None, data=None):
    body = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(BASE + path, data=body, method=method)
    req.add_header("Content-Type", "application/json"); req.add_header("clientid", "web")
    if token: req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=120) as resp:
            return json.loads(resp.read())
    except urllib.error.HTTPError as e:
        try: return json.loads(e.read())
        except Exception: return {"http": e.code}

def login(u):
    r = call("POST", "/auth/login", data={"username": u, "password": "admin123", "clientId": "web",
                                           "grantType": "password", "tenantId": "000000"})
    return r["data"]["access_token"]

ok = fail = 0
def check(name, cond, extra=""):
    global ok, fail
    if cond: ok += 1; print(f"PASS {name} {extra}")
    else: fail += 1; print(f"FAIL {name} {extra}")

t = login("teacher01")
s = login("student01")

# 0. 找另一门课程（换课程测试用）
lst = call("GET", "/edu/course/list?pageNum=1&pageSize=50", t)
courses = lst.get("rows") or []
other = next((c for c in courses if str(c.get("id")) != COURSE), None)
other_id = str(other["id"]) if other else None
print(f"courses={[c.get('title') for c in courses]} other={other_id}")

# 1. 教师按课程过滤 list
r = call("GET", f"/education/training/list?pageNum=1&pageSize=100&courseId={COURSE}", t)
rows = r.get("rows") or []
names = [x.get("name") for x in rows]
base_n = len(rows)
check("教师-list按课程过滤", r.get("code") == 200 and base_n > 0, f"n={base_n} names={names[:3]}")
check("教师-list不含其他课程实训", all(str(x.get("courseId")) == COURSE for x in rows), "")

# 2. 课程下新增实训
r = call("POST", "/education/training", t, {"courseId": COURSE, "name": "P13验证实训",
                                             "gateMode": 1, "difficulty": 2, "hours": 4, "sortOrder": 99})
check("课程下新增实训", r.get("code") == 200, str(r.get("msg"))[:60])

r = call("GET", f"/education/training/list?pageNum=1&pageSize=100&courseId={COURSE}", t)
rows = r.get("rows") or []
new_row = next((x for x in rows if x.get("name") == "P13验证实训"), None)
new_id = new_row and new_row.get("id")
check("新增后课程list+1", len(rows) == base_n + 1 and new_id, f"id={new_id}")

# 2b. 草稿对学生不可见（my/list 只返回已发布）
r = call("GET", f"/education/training/my/list?courseId={COURSE}", s)
draft_hidden = not any(x.get("name") == "P13验证实训" for x in (r.get("data") or []))
check("草稿实训对学生不可见", draft_hidden, "")

# 3. 编辑换课程
if new_id and other_id:
    r = call("GET", f"/education/training/{new_id}", t)
    d = r.get("data") or {}
    d["courseId"] = other_id
    r = call("PUT", "/education/training", t, d)
    check("编辑-换课程成功", r.get("code") == 200, str(r.get("msg"))[:60])
    r1 = call("GET", f"/education/training/list?pageNum=1&pageSize=100&courseId={COURSE}", t)
    r2 = call("GET", f"/education/training/list?pageNum=1&pageSize=100&courseId={other_id}", t)
    gone = not any(x.get("name") == "P13验证实训" for x in (r1.get("rows") or []))
    there = any(x.get("name") == "P13验证实训" for x in (r2.get("rows") or []))
    check("编辑-原课程消失", gone, "")
    check("编辑-新课程出现", there, "")
    # 改回并删除
    d["courseId"] = COURSE
    call("PUT", "/education/training", t, d)

# 4. 学生 my/list 按课程过滤
r = call("GET", f"/education/training/my/list?courseId={COURSE}", s)
mys = r.get("data") or []
check("学生-my/list按课程", r.get("code") == 200 and len(mys) > 0,
      f"n={len(mys)} names={[x.get('name') for x in mys][:3]}")

# 5. 清理
if new_id:
    r = call("DELETE", f"/education/training/{new_id}", t)
    check("清理-删除验证实训", r.get("code") == 200, "")
    r = call("GET", f"/education/training/list?pageNum=1&pageSize=100&courseId={COURSE}", t)
    check("清理后恢复基数", len(r.get("rows") or []) == base_n, "")

print(f"\n== P13 E2E {ok} pass / {fail} fail ==")
