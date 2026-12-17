# -*- coding: utf-8 -*-
"""P11 作业附件E2E：教师上传要求附件→学生下载；学生上传提交附件→教师批阅下载"""
import json
import time
import urllib.request
import urllib.error

BASE = "http://127.0.0.1:6039"
results = []


def call(method, path, token=None, data=None, timeout=300):
    body = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(BASE + path, data=body, method=method)
    req.add_header("Content-Type", "application/json")
    req.add_header("clientid", "web")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return resp.status, json.loads(resp.read())
    except urllib.error.HTTPError as e:
        try:
            return e.code, json.loads(e.read())
        except Exception:
            return e.code, {}


def upload(token, filename, content, content_type="application/octet-label"):
    boundary = "----p11boundary7f3a9c"
    parts = []
    parts.append(
        (f'--{boundary}\r\nContent-Disposition: form-data; name="file"; '
         f'filename="{filename}"\r\nContent-Type: {content_type}\r\n\r\n').encode("utf-8"))
    parts.append(content)
    parts.append(f"\r\n--{boundary}--\r\n".encode("utf-8"))
    body = b"".join(parts)
    req = urllib.request.Request(BASE + "/education/attachment/upload", data=body, method="POST")
    req.add_header("Content-Type", f"multipart/form-data; boundary={boundary}")
    req.add_header("clientid", "web")
    req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=120) as resp:
            return resp.status, json.loads(resp.read())
    except urllib.error.HTTPError as e:
        try:
            return e.code, json.loads(e.read())
        except Exception:
            return e.code, {}


def download_raw(token, att_id):
    req = urllib.request.Request(BASE + f"/education/attachment/download/{att_id}")
    req.add_header("clientid", "web")
    req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=120) as resp:
            return resp.status, resp.read(), dict(resp.headers)
    except urllib.error.HTTPError as e:
        return e.code, b"", {}


def check(name, cond, detail=""):
    results.append((name, bool(cond), str(detail)))
    print(("PASS" if cond else "FAIL") + f"  {name}  {detail}")


def login(user):
    st, lg = call("POST", "/auth/login", data={
        "username": user, "password": "admin123",
        "clientId": "web", "grantType": "password", "tenantId": "000000",
    })
    return lg.get("data", {}).get("access_token") or lg.get("data", {}).get("token", "")


COURSE_ID = "9200000000000002001"
HW_TITLE = "P11附件演示：循环结构综合练习"

# ===== 0 登录 =====
tok_t = login("teacher01")
tok_s = login("student01")
check("teacher01/student01 登录", bool(tok_t and tok_s), "")

# ===== 1 教师上传附件（要求文档） =====
doc_content = "这是作业详细要求文档的内容（P11测试用）。\n包含：题目背景、输入输出说明、评分标准。".encode("utf-8")
st, r = upload(tok_t, "作业详细要求.docx", doc_content, "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
att1 = r.get("data") or {}
check("教师-上传要求附件成功", r.get("code") == 200 and att1.get("id"), json.dumps(r, ensure_ascii=False)[:120])
check("教师-元数据完整(原名/大小/上传人)", att1.get("originalName") == "作业详细要求.docx"
      and str(att1.get("fileSize")) == str(len(doc_content)) and att1.get("uploadBy"),
      f"{att1.get('originalName')}/{att1.get('fileSize')}B")

# ===== 2 非法类型拒绝 =====
st, r_bad = upload(tok_t, "virus.exe", b"MZ...")
check("安全-禁止exe上传", r_bad.get("code") != 200, json.dumps(r_bad, ensure_ascii=False)[:100])

# ===== 3 教师建作业（带附件）并发布 =====
st, existed = call("GET", f"/education/homework/list?title={urllib.request.quote(HW_TITLE)}&pageSize=10", tok_t)
old = next((row for row in (existed.get("rows") or []) if row.get("title") == HW_TITLE), None)
hw_id = old.get("id") if old else None
if hw_id:
    st, r = call("PUT", "/education/homework", tok_t, {
        "id": hw_id, "courseId": COURSE_ID, "title": HW_TITLE,
        "description": "完成循环结构综合练习，详见附件《作业详细要求.docx》。",
        "attachmentIds": str(att1.get("id")), "language": "c", "status": 1,
    })
else:
    st, r = call("POST", "/education/homework", tok_t, {
        "courseId": COURSE_ID, "title": HW_TITLE,
        "description": "完成循环结构综合练习，详见附件《作业详细要求.docx》。",
        "attachmentIds": str(att1.get("id")), "language": "c",
    })
check("教师-保存作业(带附件ID)", r.get("code") == 200, json.dumps(r, ensure_ascii=False)[:100])
st, listed = call("GET", f"/education/homework/list?title={urllib.request.quote(HW_TITLE)}&pageSize=10", tok_t)
hw_row = next((row for row in (listed.get("rows") or []) if row.get("title") == HW_TITLE), None)
hw_id = hw_row.get("id") if hw_row else None
check("教师-作业attachmentIds已入库", hw_id and hw_row.get("attachmentIds") == str(att1.get("id")),
      f"id={hw_id} atts={hw_row.get('attachmentIds') if hw_row else None}")
if hw_id and hw_row.get("status") != 1:
    st, r = call("PUT", f"/education/homework/publish/{hw_id}", tok_t)
    check("教师-发布作业", r.get("code") == 200, "")
else:
    check("教师-发布作业(已发布)", True, "")

# ===== 4 学生看到附件并下载 =====
st, mine = call("GET", "/education/homework/my/list", tok_s)
hw_mine = next((h for h in (mine.get("data") or []) if h.get("id") == hw_id), None)
check("学生-作业列表见附件ID", hw_mine and hw_mine.get("attachmentIds") == str(att1.get("id")),
      f"atts={hw_mine.get('attachmentIds') if hw_mine else None}")
check("学生-作业列表含课程/教师/布置时间",
      hw_mine and bool(hw_mine.get("courseName")) and bool(hw_mine.get("teacherName"))
      and bool(hw_mine.get("startTime") or hw_mine.get("createTime")),
      f"course={hw_mine.get('courseName') if hw_mine else None} teacher={hw_mine.get('teacherName') if hw_mine else None}")
st, att_list = call("GET", f"/education/attachment/list/{att1.get('id')}", tok_s)
att_info = (att_list.get("data") or [{}])[0]
check("学生-附件信息接口", att_info.get("originalName") == "作业详细要求.docx", json.dumps(att_list, ensure_ascii=False)[:120])
st, blob, headers = download_raw(tok_s, att1.get("id"))


def header(name):
    for k, v in headers.items():
        if k.lower() == name.lower():
            return v
    return ""


check("学生-下载附件字节一致", st == 200 and blob == doc_content, f"{len(blob)}B ct={header('Content-Type')[:40]}")
check("学生-下载响应带文件名头", "docx" in header("Content-Disposition"),
      header("Content-Disposition")[:80])

# ===== 5 学生上传提交附件 + 提交作业 =====
zip_content = b"PK\x03\x04 fake project source archive for p11 " * 40
st, r = upload(tok_s, "项目源码包.zip", zip_content, "application/zip")
att2 = r.get("data") or {}
check("学生-上传源码包成功", r.get("code") == 200 and att2.get("id"), json.dumps(r, ensure_ascii=False)[:100])
code = "#include <stdio.h>\nint main()\n{\n    int s = 0;\n    for (int i = 1; i <= 100; i++) s += i;\n    printf(\"%d\", s);\n    return 0;\n}\n"
st, r = call("POST", "/education/homework/submit", tok_s, {
    "courseId": COURSE_ID, "bizType": 2, "bizId": str(hw_id),
    "code": code, "attachmentIds": str(att2.get("id")),
})
sub = r.get("data") or {}
check("学生-提交作业(带附件)", r.get("code") == 200 and sub.get("attachmentIds") == str(att2.get("id")),
      f"客观{sub.get('objectiveScore')} atts={sub.get('attachmentIds')}")

# ===== 6 教师批阅侧下载学生附件 =====
st, subs = call("GET", f"/education/homework/{hw_id}/submissions?pageNum=1&pageSize=10", tok_t)
rows = subs.get("rows") or []
row = next((x for x in rows if x.get("attachmentIds") == str(att2.get("id"))), None)
check("教师-提交列表见学生附件", bool(row), f"rows={len(rows)}")
if row:
    st, blob2, h2 = download_raw(tok_t, att2.get("id"))
    check("教师-下载学生源码包字节一致", st == 200 and blob2 == zip_content, f"{len(blob2)}B")

# ===== 7 无登录拒绝（RuoYi约定：HTTP 200，body.code=401） =====
code_body = None
try:
    req = urllib.request.Request(BASE + f"/education/attachment/download/{att1.get('id')}")
    req.add_header("clientid", "web")
    with urllib.request.urlopen(req, timeout=10) as resp:
        code_body = json.loads(resp.read()).get("code")
except urllib.error.HTTPError as e:
    try:
        code_body = json.loads(e.read()).get("code")
    except Exception:
        code_body = e.code
check("安全-未登录不能下载", code_body in (401, 403), f"body.code={code_body}")

print(f"\n===== P11 附件E2E: {sum(1 for _, ok, _ in results if ok)}/{len(results)} =====")
exit(0 if all(ok for _, ok, _ in results) else 1)
