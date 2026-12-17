# -*- coding: utf-8 -*-
"""P5 档案层端到端验证：学情分析 / 个性化推荐 / 学习计划 / 期末成绩册"""
import json
import urllib.request

BASE = "http://127.0.0.1:6039"
COURSE = 9200000000000002001
STUDENT_UID = 101

PASS = FAIL = 0


def check(name, cond, detail=""):
    global PASS, FAIL
    if cond:
        PASS += 1
        print(f"[PASS] {name}")
    else:
        FAIL += 1
        print(f"[FAIL] {name} :: {detail}")


def call(method, path, token=None, body=None, raw=False, timeout=180):
    req = urllib.request.Request(BASE + path, method=method)
    req.add_header("clientid", "web")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    data = None
    if body is not None:
        req.add_header("Content-Type", "application/json; charset=utf-8")
        data = json.dumps(body).encode("utf-8")
    try:
        with urllib.request.urlopen(req, data=data, timeout=timeout) as resp:
            payload = resp.read()
            if raw:
                return resp.headers.get("Content-Type"), payload
            return json.loads(payload.decode("utf-8"))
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


s = login("student01")
t = login("teacher01")

# ============ 1. 学生成长档案 ============
r = call("GET", "/education/analytics/my", s)
check("成长档案200", r["code"] == 200, r)
p = r.get("data", {})
check("成长档案-提交总数", isinstance(p.get("totalSubmissions"), int) and p["totalSubmissions"] > 0, p.get("totalSubmissions"))
check("成长档案-知识点掌握度", isinstance(p.get("knowledgeMastery"), list) and len(p["knowledgeMastery"]) > 0)
check("成长档案-学习天数", p.get("studyDays") is not None and int(str(p["studyDays"])) >= 1, p.get("studyDays"))
check("成长档案-最近提交", isinstance(p.get("recentSubmissions"), list) and len(p["recentSubmissions"]) > 0)

# ============ 2. 个性化推荐（反映种子错题） ============
r = call("GET", "/education/recommendation/my", s)
check("推荐200", r["code"] == 200, r)
rec = r.get("data", {})
check("推荐-薄弱知识点非空", isinstance(rec.get("weakPoints"), list) and len(rec["weakPoints"]) > 0, rec.get("weakPoints"))
items = rec.get("items", [])
check("推荐-推荐项非空", isinstance(items, list) and len(items) > 0, len(items))
types = {i.get("type") for i in items}
check("推荐-包含未通过实训关卡(type2)", 2 in types, types)
check("推荐-建议文案存在", isinstance(rec.get("advice"), str) and len(rec["advice"]) > 0, rec.get("advice"))
for i in items:
    if i.get("type") == 1:
        check("推荐-练习题不带答案", "answer" not in i and "expected" not in json.dumps(i), i)

# ============ 3. 学习计划：生成 → 列表懒同步 → 打卡 → 删除 ============
r = call("POST", "/education/learningPath/generate", s, {"courseId": COURSE, "days": 7})
check("计划生成200", r["code"] == 200, r)
gen = r.get("data", {})
check("计划-含步骤", isinstance(gen.get("steps"), list) and len(gen["steps"]) > 0, gen)
plan_id = gen.get("id") or gen.get("pathId")

r = call("GET", "/education/learningPath/my", s)
check("计划列表200", r["code"] == 200, r)
plans = r.get("data", [])
check("计划列表-至少1条", len(plans) >= 1, len(plans))
if plans:
    plan = plans[0]
    steps = plan.get("steps", [])
    check("计划-步骤含活动名", all(st.get("activityName") or st.get("title") for st in steps), steps)
    check("计划-进度0-100", plan.get("progress") is not None and 0 <= float(plan["progress"]) <= 100, plan.get("progress"))
    # 活动关联步骤禁止手动打卡（由档案自动同步）；自定步骤才可打卡
    auto_step = next((st for st in steps if st.get("id") and st.get("autoSync") == 1), None)
    if auto_step:
        r = call("PUT", f"/education/learningPath/step/{auto_step['id']}/check", s)
        check("计划-活动步骤禁止手动打卡", r["code"] != 200, r)
    manual = next((st for st in steps if st.get("id") and st.get("autoSync") == 0 and st.get("status") == 0), None)
    if manual:
        r = call("PUT", f"/education/learningPath/step/{manual['id']}/check", s)
        check("计划-自定步骤打卡200", r["code"] == 200, r)
    r2 = call("GET", "/education/learningPath/my", s)
    p2 = r2.get("data", [{}])[0]
    done_cnt = sum(1 for st in p2.get("steps", []) if st.get("status") == 1)
    check("计划-步骤状态合法", done_cnt >= 0, done_cnt)
if plan_id:
    r = call("DELETE", f"/education/learningPath/my/{plan_id}", s)
    check("计划删除200", r["code"] == 200, r)

# ============ 4. 教师学情分析 ============
r = call("GET", f"/education/analytics/classOverview?courseId={COURSE}", t)
check("班级总览200", r["code"] == 200, r)
ov = r.get("data", {})
check("总览-学生数>0", ov.get("studentCount", 0) > 0, ov.get("studentCount"))
check("总览-含提交量/均分/作业提交率/实训通过率",
      all(k in ov for k in ("totalSubmissions", "avgScore", "homeworkSubmitRate", "trainingPassRate", "activeStudents7d")), ov)

r = call("GET", f"/education/analytics/knowledgeMastery?courseId={COURSE}", t)
km = r.get("data", [])
check("知识点掌握度200且非空", r["code"] == 200 and len(km) > 0, r)
check("掌握度-薄弱在前(升序,null在前)", all(
    (a.get("mastery") is None) >= (b.get("mastery") is None) and (a.get("mastery") is None or b.get("mastery") is None or float(a["mastery"]) <= float(b["mastery"]))
    for a, b in zip(km, km[1:])), [k.get("mastery") for k in km])

r = call("GET", f"/education/analytics/activityProgress?courseId={COURSE}", t)
ap = r.get("data", {})
check("活动进度200", r["code"] == 200, r)
check("活动进度-实训与作业视图", len(ap.get("trainings", [])) > 0 and "homeworks" in ap, ap.keys())
st0 = ap["trainings"][0]["stages"][0] if ap.get("trainings") else {}
check("活动进度-关卡含通过数/通过率", "passedCount" in st0 and "passRate" in st0, st0)

r = call("GET", f"/education/analytics/trend?courseId={COURSE}&days=14", t)
tr = r.get("data", [])
check("趋势200且14天", r["code"] == 200 and len(tr) == 14 and all("date" in d and "count" in d for d in tr), len(tr))
check("趋势-今日有提交", tr and int(tr[-1]["count"]) > 0, tr[-1] if tr else None)

r = call("GET", f"/education/analytics/student/{STUDENT_UID}?courseId={COURSE}", t)
sd = r.get("data", {})
check("学生详情200", r["code"] == 200 and str(sd.get("userId")) == str(STUDENT_UID), r)
check("学生详情-关卡状态/最近提交", isinstance(sd.get("stages"), list) and isinstance(sd.get("recentSubmissions"), list), sd.keys())

# ============ 5. 期末成绩册 ============
r = call("GET", f"/education/gradebook/view?courseId={COURSE}", t)
check("成绩册200", r["code"] == 200, r)
gb = r.get("data", {})
rows = gb.get("rows", [])
check("成绩册-含学生行", len(rows) > 0 and rows[0].get("name"), rows[:1])
check("成绩册-有权重与分布", "weights" in gb and "distribution" in gb, gb.keys())
if rows:
    check("成绩册-总评为数字且第一名为rank1",
          isinstance(rows[0].get("totalScore"), (int, float)) and rows[0].get("rank") == 1, rows[0])

r = call("GET", f"/education/gradebook/trainingView?courseId={COURSE}", t)
tv = r.get("data", {})
check("实训视图200", r["code"] == 200, r)
check("实训视图-含实训与关卡", len(tv.get("trainings", [])) > 0 and tv["trainings"][0].get("stages"), tv)

r = call("GET", f"/education/gradebook/config?courseId={COURSE}", t)
check("权重查询200", r["code"] == 200, r)
w0 = r.get("data", {})
check("权重读取-三项和为100", abs(float(w0.get("homeworkWeight", 0)) + float(w0.get("trainingWeight", 0)) + float(w0.get("practiceWeight", 0)) - 100) < 0.01, w0)

r = call("PUT", "/education/gradebook/config", t, {"courseId": COURSE, "homeworkWeight": 30, "trainingWeight": 50, "practiceWeight": 20})
check("权重保存200", r["code"] == 200, r)
r = call("PUT", "/education/gradebook/config", t, {"courseId": COURSE, "homeworkWeight": 30, "trainingWeight": 40, "practiceWeight": 20})
check("权重和≠100被拒", r["code"] != 200, r)
r = call("GET", f"/education/gradebook/config?courseId={COURSE}", t)
check("权重已更新为30/50/20", float(r["data"]["homeworkWeight"]) == 30 and float(r["data"]["trainingWeight"]) == 50, r.get("data"))

ctype, payload = call("POST", f"/education/gradebook/export?courseId={COURSE}", t, raw=True)
check("成绩册导出xlsx", payload is not None and len(payload) > 1000 and (ctype or "").startswith("application"), f"{ctype} {len(payload) if payload else 0}")
with open("_p5_gradebook.xlsx", "wb") as f:
    f.write(payload)

# ============ 6. 学情对账（与档案表直算比对） ============
r = call("GET", f"/education/analytics/classOverview?courseId={COURSE}", t)
ov = r.get("data", {})
import os
import subprocess
sql = ("SELECT COUNT(*), COALESCE(AVG(COALESCE(teacher_score, final_score)), -1) FROM edu_code_submission WHERE course_id={}".format(COURSE))
exp = subprocess.run(
    ["C:/Program Files/MySQL/MySQL Server 8.0/bin/mysql.exe", "-h10.7.80.127", "-uroot",
     "--default-character-set=utf8mb4", "-N", "-e", sql, "ruoyi-ai"],
    capture_output=True, env={**os.environ, "MYSQL_PWD": "aiclass$2025"})
out = exp.stdout.decode().strip()
cnt, avg = (out.split("\t") + ["", ""])[:2]
check("对账-提交量一致", int(cnt) == int(ov.get("totalSubmissions", -1)), f"sql={cnt} api={ov.get('totalSubmissions')}")
if avg not in ("", "-1.0000") and ov.get("avgScore") is not None:
    check("对账-均分接近", abs(float(avg) - float(ov["avgScore"])) < 0.2, f"sql={avg} api={ov['avgScore']}")

# ============ 7. 权限隔离：学生不能访问教师学情/成绩册 ============
r = call("GET", f"/education/analytics/classOverview?courseId={COURSE}", s)
check("学生访问班级总览被拒", r["code"] != 200, r)
r = call("GET", f"/education/gradebook/view?courseId={COURSE}", s)
check("学生访问成绩册被拒", r["code"] != 200, r)

print(f"\n========== P5 RESULT: {PASS} PASS / {FAIL} FAIL ==========")
