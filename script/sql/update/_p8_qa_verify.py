# -*- coding: utf-8 -*-
"""P8 答疑回归：知识库创建(新权限) + Mapper化答疑全链路 + IDOR归属校验"""
import json
import os
import subprocess
import urllib.request

BASE = "http://127.0.0.1:6039"
MYSQL = r"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
DB_ENV = {**os.environ, "MYSQL_PWD": "aiclass$2025"}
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


def sql(stmt):
    return subprocess.run(
        [MYSQL, "-h", "10.7.80.127", "-uroot", "--default-character-set=utf8mb4",
         "ruoyi-ai", "-N", "-e", stmt],
        env=DB_ENV, capture_output=True, text=True,
    )


# ===== 0 teacher01 重新登录（携带新授予的 teaching:knowledge:* 权限） =====
st, lg = call("POST", "/auth/login", data={
    "username": "teacher01", "password": "admin123",
    "clientId": "web", "grantType": "password", "tenantId": "000000",
})
tok_t = lg.get("data", {}).get("access_token", "")
check("teacher01 登录", bool(tok_t), "")

KNAME = "C语言程序设计课程知识库"
# ===== 1 创建知识库（走真实API，验证新权限生效） =====
st, sv = call("POST", "/teaching/knowledge/save", tok_t, {
    "kname": KNAME, "share": 1,
    "description": "程序设计课程配套教材知识点知识库，供智能答疑检索",
    "retrieveLimit": 5, "textBlockSize": 512, "vectorModelName": "milvus",
    "systemPrompt": "你是C语言程序设计课程助教，请依据参考资料用中文清晰作答。",
})
check("知识库-创建(新权限)", st == 200 and sv.get("code") == 200, str(sv.get("msg")))

st, kl = call("GET", "/teaching/knowledge/list?pageNum=1&pageSize=10", tok_t)
rows = kl.get("rows", [])
kb = next((r for r in rows if r.get("kname") == KNAME), None)
check("知识库-列表可见", kb is not None, f"{len(rows)}个")
kid = str(kb["kid"]) if kb else ""
kb_id = str(kb["id"]) if kb else ""
check("知识库-取得kid", bool(kid), kid)

# ===== 2 直接种入知识片段（local-retrieval-only 检索源） =====
frags = [
    (1, "scanf 函数用于从标准输入读取数据，printf 函数用于格式化输出。scanf 使用 %d 读取整数、%f 读取浮点数；printf 通过格式控制字符串输出。使用 scanf 时普通变量前需加取地址符 &，数组名本身即地址无需加 &。"),
    (2, "for 循环是 C 语言最常用的计数循环，由初始化、循环条件、步进表达式三部分组成，常配合数组完成批量数据的累加与统计。"),
    (3, "指针是存放地址的变量，数组名代表首元素地址；通过指针可以间接访问内存，数组下标访问等价于指针偏移访问。"),
]
sql(f"DELETE FROM knowledge_fragment WHERE kid='{kid}'")
for idx, content in frags:
    esc = content.replace("\\", "\\\\").replace("'", "\\'")
    r = sql(
        f"INSERT INTO knowledge_fragment(kid, fid, idx, content, create_time) "
        f"VALUES('{kid}', 'p8demo-{idx}', {idx}, '{esc}', NOW())"
    )
    if r.returncode != 0:
        print("SQL FAIL:", r.stderr[:200])
check("知识片段-种入3条", sql(f"SELECT COUNT(*) FROM knowledge_fragment WHERE kid='{kid}'").stdout.strip() == "3", "")

# ===== 3 student01 答疑提问（Mapper: ensureSession插入 + saveMessage×2） =====
st, lg2 = call("POST", "/auth/login", data={
    "username": "student01", "password": "admin123",
    "clientId": "web", "grantType": "password", "tenantId": "000000",
})
tok_s = lg2.get("data", {}).get("access_token", "")
check("student01 登录", bool(tok_s), "")

QUESTION = "C语言中 scanf 和 printf 怎么使用？"
st, qa = call("POST", "/teaching/qa/ask", tok_s, {"knowledgeId": kb_id, "question": QUESTION})
qd = qa.get("data", {}) if qa.get("code") == 200 else {}
check("答疑-ask返回答案", qa.get("code") == 200 and len(str(qd.get("answer", ""))) > 20,
      str(qd.get("answer", ""))[:60])
check("答疑-命中参考资料", len(qd.get("references", [])) >= 1, f"{len(qd.get('references', []))}条")
sid = qd.get("sessionId")
check("答疑-创建会话ID", sid is not None, str(sid))

# ===== 4 会话列表/消息（Mapper查询路径） =====
st, sl = call("GET", f"/teaching/qa/session/list?knowledgeId={kb_id}", tok_s)
sess = sl.get("data", [])
check("会话列表-归属本人", sl.get("code") == 200 and any(str(s["id"]) == str(sid) for s in sess), f"{len(sess)}个")

st, ml = call("GET", f"/teaching/qa/session/messages?sessionId={sid}", tok_s)
msgs = ml.get("data", [])
roles = [m["role"] for m in msgs]
check("会话消息-user+assistant持久化", ml.get("code") == 200 and roles == ["user", "assistant"], str(roles))
check("会话消息-assistant带引用", msgs and len(msgs[-1].get("references", [])) >= 1, "")

# ===== 5 追问（Mapper: ensureSession更新路径） =====
st, qa2 = call("POST", "/teaching/qa/ask", tok_s, {
    "knowledgeId": kb_id, "question": "那么 printf 输出浮点数保留两位小数怎么写？", "sessionId": sid,
})
check("追问-同会话更新", qa2.get("code") == 200 and str(qa2.get("data", {}).get("sessionId")) == str(sid), "")
st, ml2 = call("GET", f"/teaching/qa/session/messages?sessionId={sid}", tok_s)
check("追问-消息累计4条", len(ml2.get("data", [])) == 4, f"{len(ml2.get('data', []))}条")

# ===== 6 IDOR：admin（全权限非属主）访问 student01 会话必须被归属校验拒绝 =====
st, lg3 = call("POST", "/auth/login", data={
    "username": "admin", "password": "admin123",
    "clientId": "web", "grantType": "password", "tenantId": "000000",
})
tok_a = lg3.get("data", {}).get("access_token", "")
st, xs = call("GET", f"/teaching/qa/session/messages?sessionId={sid}", tok_a)
rejected = st != 200 or xs.get("code") != 200 or "无权" in str(xs.get("msg", ""))
check("IDOR-他人会话被拒", rejected, f"HTTP{st} {str(xs.get('msg'))[:30]}")

# ===== 7 DB 落库核对 =====
cnt = sql(f"SELECT COUNT(*) FROM teaching_qa_message WHERE session_id={sid}").stdout.strip()
check("DB-消息落库4条", cnt == "4", cnt)
own = sql(f"SELECT user_id FROM teaching_qa_session WHERE id={sid}").stdout.strip()
check("DB-会话归属student01", own == "101", own)

ok = sum(1 for _, c, _ in results if c)
print(f"\n===== P8 QA {ok}/{len(results)} PASS =====")
raise SystemExit(0 if ok == len(results) else 1)
