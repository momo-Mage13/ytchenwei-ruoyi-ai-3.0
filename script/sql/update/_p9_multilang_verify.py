# -*- coding: utf-8 -*-
"""P9 多语言判分E2E：C++/Java/Python 练习题 + Python实训工作台 + Python诊断 + 教师作业语言字段"""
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
        with urllib.request.urlopen(req, timeout=300) as resp:
            return resp.status, json.loads(resp.read())
    except urllib.error.HTTPError as e:
        try:
            return e.code, json.loads(e.read())
        except Exception:
            return e.code, {}


def check(name, cond, detail=""):
    results.append((name, bool(cond), str(detail)))
    print(("PASS" if cond else "FAIL") + f"  {name}  {detail}")


def login(user):
    st, lg = call("POST", "/auth/login", data={
        "username": user, "password": "admin123",
        "clientId": "web", "grantType": "password", "tenantId": "000000",
    })
    return lg.get("data", {}).get("access_token") or lg.get("data", {}).get("token", "")


def judge_cases(sub):
    try:
        obj = json.loads(sub.get("judgeJson") or "null")
    except Exception:
        return []
    if isinstance(obj, list):
        return obj
    if isinstance(obj, dict):
        return obj.get("cases") or []
    return []


stok = login("student01")
check("student01 登录", bool(stok), "")

# ===== 1 题库：定位三种语言的编程题 =====
st, qs = call("GET", "/education/exercise/practice/list", stok)
q_list = qs.get("data", [])
q_cpp = next((q for q in q_list if "C++" in q.get("title", "")), None)
q_java = next((q for q in q_list if "Java" in q.get("title", "")), None)
q_py = next((q for q in q_list if "Python" in q.get("title", "")), None)
check("题库-三种语言题目存在", bool(q_cpp and q_java and q_py),
      f"cpp={bool(q_cpp)} java={bool(q_java)} py={bool(q_py)}")
check("题库-language字段下发", q_cpp and q_cpp.get("language") == "cpp" and
      q_java.get("language") == "java" and q_py.get("language") == "python",
      f"{q_cpp.get('language')}/{q_java.get('language')}/{q_py.get('language')}")

# ===== 2 C++ 判分（正确/错误） =====
code_cpp_ok = (
    "#include <iostream>\n"
    "using namespace std;\n"
    "int main()\n{\n"
    "    int a, b;\n"
    "    cin >> a >> b;\n"
    "    cout << a + b;\n"
    "    return 0;\n}\n"
)
st, r = call("POST", "/education/exercise/submit", stok, {
    "courseId": str(q_cpp["courseId"]), "bizType": 3, "bizId": str(q_cpp["id"]), "code": code_cpp_ok,
})
rd = r.get("data", {}) if r.get("code") == 200 else {}
cases = judge_cases(rd)
check("C++-正确代码客观分100", rd.get("objectiveScore") == 100,
      f"客观{rd.get('objectiveScore')} 综合{rd.get('finalScore')}")
check("C++-用例全过+language标记", len(cases) >= 2 and all(c.get("passed") for c in cases)
      and rd.get("language") == "cpp", f"{len(cases)}例 language={rd.get('language')}")

code_cpp_bad = code_cpp_ok.replace("a + b", "a - b")
st, r = call("POST", "/education/exercise/submit", stok, {
    "courseId": str(q_cpp["courseId"]), "bizType": 3, "bizId": str(q_cpp["id"]), "code": code_cpp_bad,
})
rd2 = r.get("data", {}) if r.get("code") == 200 else {}
check("C++-错误代码客观分0", rd2.get("objectiveScore") == 0 and
      any(not c.get("passed") for c in judge_cases(rd2)),
      f"客观{rd2.get('objectiveScore')}")

# ===== 3 Java 判分（正确 + 类名错误提示） =====
code_java_ok = (
    "import java.util.Scanner;\n"
    "public class Main {\n"
    "    public static void main(String[] args) {\n"
    "        Scanner sc = new Scanner(System.in);\n"
    "        int a = sc.nextInt(), b = sc.nextInt();\n"
    "        System.out.println(a + b);\n"
    "    }\n"
    "}\n"
)
st, r = call("POST", "/education/exercise/submit", stok, {
    "courseId": str(q_java["courseId"]), "bizType": 3, "bizId": str(q_java["id"]), "code": code_java_ok,
})
jd = r.get("data", {}) if r.get("code") == 200 else {}
check("Java-正确代码客观分100", jd.get("objectiveScore") == 100,
      f"客观{jd.get('objectiveScore')} 综合{jd.get('finalScore')}")

code_java_bad = code_java_ok.replace("class Main {", "class Main2 {")
st, r = call("POST", "/education/exercise/submit", stok, {
    "courseId": str(q_java["courseId"]), "bizType": 3, "bizId": str(q_java["id"]), "code": code_java_bad,
})
jd2 = r.get("data", {}) if r.get("code") == 200 else {}
check("Java-类名错误编译失败+友好提示", jd2.get("objectiveScore") == 0 and
      "Main" in str(jd2.get("compileLog", "")),
      f"客观{jd2.get('objectiveScore')} log={str(jd2.get('compileLog',''))[:60]}")

# ===== 4 Python 判分 =====
code_py_ok = (
    "n = int(input())\n"
    "scores = list(map(int, input().split()))\n"
    "print(f\"{sum(scores)/n:.2f}\")\n"
)
st, r = call("POST", "/education/exercise/submit", stok, {
    "courseId": str(q_py["courseId"]), "bizType": 3, "bizId": str(q_py["id"]), "code": code_py_ok,
})
pd = r.get("data", {}) if r.get("code") == 200 else {}
check("Python-正确代码客观分100", pd.get("objectiveScore") == 100,
      f"客观{pd.get('objectiveScore')} 综合{pd.get('finalScore')}")

# ===== 5 Python 实训工作台 =====
st, tl = call("GET", "/education/training/my/list", stok)
tr_py = next((t for t in tl.get("data", []) if "Python" in t.get("name", "")), None)
check("实训-Python实训可见", bool(tr_py), tr_py.get("name") if tr_py else "无")
st, wb = call("GET", f"/education/training/my/{tr_py['id']}/workbench", stok)
wbd = wb.get("data", {})
stages = wbd.get("stages", [])
s1 = next((s for s in stages if "求和" in s.get("name", "")), None)
s2 = next((s for s in stages if "成绩统计" in s.get("name", "")), None)
check("实训-关卡language=python", s1 is not None and s1.get("language") == "python" and
      (s2 is None or s2.get("language") == "python"), f"s1={s1 and s1.get('language')}")

st, rr = call("POST", "/education/training/my/run", stok, {
    "stageId": str(s1["id"]),
    "code": "a, b = map(int, input().split())\nprint(a + b)\n",
    "stdin": "3 5",
})
run_out = str(rr.get("data", {}).get("stdout", ""))
check("实训-run-Python输出8", rr.get("code") == 200 and run_out.strip() == "8", run_out[:30])

st, r = call("POST", "/education/training/my/submit", stok, {
    "courseId": str(tr_py["courseId"]), "bizType": 4, "bizId": str(s1["id"]),
    "code": "a, b = map(int, input().split())\nprint(a + b)\n",
})
t1 = r.get("data", {}) if r.get("code") == 200 else {}
check("实训-提交第1关通过", t1.get("objectiveScore") == 100 and
      int(t1.get("finalScore") or 0) >= 60 and t1.get("language") == "python",
      f"客观{t1.get('objectiveScore')} 综合{t1.get('finalScore')}")

st, r = call("POST", "/education/training/my/submit", stok, {
    "courseId": str(tr_py["courseId"]), "bizType": 4, "bizId": str(s2["id"]),
    "code": "n = int(input())\nscores = list(map(int, input().split()))\n"
            "print(f\"sum={sum(scores)},avg={sum(scores)/n:.2f}\")\n",
})
t2 = r.get("data", {}) if r.get("code") == 200 else {}
check("实训-提交第2关通过", t2.get("objectiveScore") == 100 and
      int(t2.get("finalScore") or 0) >= 60, f"客观{t2.get('objectiveScore')} 综合{t2.get('finalScore')}")

# ===== 6 Python 代码诊断 =====
code_diag_py = (
    "n = input()\n"
    "scores = input().split()\n"
    "print(sum(scores) / len(scores))\n"  # 字符串列表直接sum => 运行时错误
)
st, diag = call("POST", "/education/diagnosis/submit", stok, {
    "code": code_diag_py, "language": "python",
})
dd = diag.get("data", {}) if diag.get("code") == 200 else {}
try:
    jj = json.loads(dd.get("judgeJson") or "{}")
except Exception:
    jj = {}
check("诊断-Python结构化结果", bool(jj.get("errorType")) and bool(jj.get("suggestions")),
      f"errorType={jj.get('errorType')}")

code_diag_cpp = (
    "#include <iostream>\n"
    "using namespace std;\n"
    "int main()\n{\n"
    "    int n; cin >> n;\n"
    "    int a[10];\n"
    "    for (int i = 0; i < n; i++) cin >> a[i];\n"
    "    cout << a[0] / (n - n);\n"  # 除零风险
    "    return 0;\n}\n"
)
st, diag = call("POST", "/education/diagnosis/submit", stok, {
    "code": code_diag_cpp, "language": "cpp",
})
dd2 = diag.get("data", {}) if diag.get("code") == 200 else {}
try:
    jj2 = json.loads(dd2.get("judgeJson") or "{}")
except Exception:
    jj2 = {}
check("诊断-C++结构化结果", bool(jj2.get("errorType")) and bool(jj2.get("suggestions")),
      f"errorType={jj2.get('errorType')}")

# ===== 7 教师端：作业语言字段 =====
ttok = login("teacher01")
check("teacher01 登录", bool(ttok), "")
st, hw = call("POST", "/education/homework", ttok, {
    "courseId": str(q_py["courseId"]), "title": "P9验证-Python作业(勿留)", "language": "python",
    "description": "E2E临时作业", "status": 0,
})
hw_id = hw.get("data") if isinstance(hw.get("data"), str) else None
if not hw_id:
    st, hlist = call("GET", "/education/homework/list?pageNum=1&pageSize=50", ttok)
    row = next((h for h in hlist.get("rows", []) if "P9验证" in h.get("title", "")), None)
    hw_id = str(row["id"]) if row else None
ok_lang = False
if hw_id:
    st, hd = call("GET", f"/education/homework/{hw_id}", ttok)
    ok_lang = hd.get("data", {}).get("language") == "python"
    call("DELETE", f"/education/homework/{hw_id}", ttok)
check("教师-作业language字段保存", ok_lang, f"id={hw_id}")

# ===== 汇总 =====
passed = sum(1 for _, ok, _ in results if ok)
print(f"\n===== P9 多语言E2E: {passed}/{len(results)} =====")
raise SystemExit(0 if passed == len(results) else 1)
