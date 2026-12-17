# -*- coding: utf-8 -*-
"""P7 探测：student01 各学生端端点的真实响应结构"""
import json
import urllib.request

BASE = "http://127.0.0.1:6039"


def call(method, path, token=None, data=None):
    body = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(BASE + path, data=body, method=method)
    req.add_header("Content-Type", "application/json")
    req.add_header("clientid", "web")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=60) as resp:
            return resp.status, json.loads(resp.read())
    except urllib.error.HTTPError as e:
        try:
            return e.code, json.loads(e.read())
        except Exception:
            return e.code, {}


st, login = call("POST", "/auth/login", data={
    "username": "student01", "password": "admin123",
    "clientId": "web", "grantType": "password", "tenantId": "000000",
})
tok = login.get("data", {}).get("access_token", "")
print("login:", st, bool(tok))

probes = [
    ("training my/list", "/education/training/my/list"),
    ("homework my/list", "/education/homework/my/list"),
    ("exercise practice/list", "/education/exercise/practice/list"),
    ("exercise my/stats", "/education/exercise/my/stats"),
    ("recommendation my", "/education/recommendation/my"),
    ("analytics my", "/education/analytics/my"),
    ("learningPath my", "/education/learningPath/my"),
    ("diagnosis my/list", "/education/diagnosis/my/list"),
]
for name, path in probes:
    st, r = call("GET", path, tok)
    s = json.dumps(r, ensure_ascii=False)
    print(f"\n### {name} [{st}] {s[:700]}")
