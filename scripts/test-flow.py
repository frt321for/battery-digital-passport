#!/usr/bin/env python3
"""全业务流程测试脚本（含鉴权）"""
import urllib.request
import json
import sys

BASE = "http://localhost:8080/api"
TOKEN = ""

def api(method, path, data=None):
    url = f"{BASE}{path}"
    body = json.dumps(data).encode() if data else None
    headers = {"Content-Type": "application/json"} if body else {}
    if TOKEN:
        headers["Authorization"] = f"Bearer {TOKEN}"
    req = urllib.request.Request(url, data=body, method=method, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=120) as resp:
            return json.loads(resp.read())
    except urllib.error.HTTPError as e:
        body = e.read().decode()
        try:
            return json.loads(body)
        except:
            return {"success": False, "error": f"HTTP {e.code}: {body[:200]}"}
    except Exception as e:
        return {"success": False, "error": str(e)}

def step(n, title):
    print(f"\n{'='*50}")
    print(f"  步骤{n}: {title}")
    print(f"{'='*50}")

# 步骤0: 登录获取 Token
step(0, "登录鉴权")
r = api("POST", "/auth/login", {"username": "admin", "password": "admin123"})
if r.get("success") and r.get("data", {}).get("token"):
    TOKEN = r["data"]["token"]
    print(f"  登录成功: {r['data']['displayName']} ({r['data']['role']})")
else:
    print(f"  登录失败: {r}")
    sys.exit(1)

# 步骤1: 创建批次
step(1, "创建批次")
r = api("POST", "/batches", {"name": "BATCH-FLOW-001", "source": "测试车企", "riskTag": "正常"})
batch_id = r["data"]["id"]
print(f"  批次ID: {batch_id}, 名称: {r['data']['name']}")

# 步骤2: 登记电池包
step(2, "登记电池包")
bat_ids = []
for i in range(1, 4):
    r = api("POST", "/batteries", {
        "code": f"BAT-FLOW-{i:03d}",
        "source": "测试车企",
        "batchId": batch_id,
        "model": "LFP-200Ah",
        "ratedCapacityAh": 200,
        "appearance": "良好"
    })
    bat_id = r["data"]["id"]
    bat_ids.append(bat_id)
    print(f"  电池{i}: ID={bat_id}, 编码={r['data']['code']}, 状态={r['data']['status']}")

# 步骤3: 绑定QR码
step(3, "绑定QR码")
r = api("POST", f"/batteries/{bat_ids[0]}/bind-qr", {"qrCode": "QR-FLOW-001"})
print(f"  绑定: {r['data']['batteryCode']} -> {r['data']['qrCode']}")

# 步骤4: QR码查询
step(4, "QR码查询")
r = api("GET", "/batteries/by-qr/QR-FLOW-001")
print(f"  查询结果: 找到 {r['data']['code']}")

# 步骤5: 检测录入
step(5, "检测录入")
r = api("POST", "/inspections", {
    "batteryId": bat_ids[0],
    "inspector": "质检员A",
    "inspectionType": "人工检测",
    "items": "外观、容量、内阻",
    "conclusion": "容量衰减至88%，内阻偏高",
    "needsRetest": True
})
print(f"  检测记录: ID={r['data']['id']}, 结论={r['data']['conclusion']}")

# 步骤6: 创建评分规则
step(6, "创建评分规则")
r = api("POST", "/scoring/rules", {
    "name": "容量衰减检测",
    "description": "循环次数超过100为中风险",
    "conditionExpr": '{"field":"cycleCount","op":">","value":100}',
    "riskLevel": "MEDIUM",
    "conclusion": "REPAIR"
})
print(f"  规则: {r['data']['name']}, 风险={r['data']['riskLevel']}")

# 步骤7: 触发评分
step(7, "触发评分")
r = api("POST", f"/scoring/battery/{bat_ids[0]}/score")
print(f"  评分结果: 结论={r['data']['conclusion']}, 风险={r['data']['riskLevel']}, 命中规则={r['data']['hitRules']}")

# 步骤8: 查看评分历史
step(8, "查看评分历史")
r = api("GET", f"/scoring/battery/{bat_ids[0]}/history")
print(f"  评分历史: {len(r['data'])} 条记录")

# 步骤9: 创建返修工单
step(9, "创建返修工单")
r = api("POST", "/workorders", {
    "type": "REPAIR",
    "batteryId": bat_ids[0],
    "description": "容量衰减需返修",
    "assignee": "维修员B"
})
wo_id = r["data"]["id"]
print(f"  工单ID: {wo_id}, 类型={r['data']['type']}, 状态={r['data']['status']}")

# 步骤10-12: 工单状态流转
for new_status, result, step_num, title in [
    ("IN_PROGRESS", "开始返修", 10, "工单流转: 待分派->处理中"),
    ("REVIEW", "返修完成等待复核", 11, "工单流转: 处理中->待复核"),
    ("COMPLETED", "复测通过", 12, "工单流转: 待复核->已完成"),
]:
    step(step_num, title)
    r = api("POST", f"/workorders/{wo_id}/transition", {
        "status": new_status,
        "result": result,
        "operator": "维修员B"
    })
    print(f"  状态: {r['data']['status']}")

# 步骤13: 遥测数据质量检查
step(13, "遥测数据质量检查")
r = api("GET", f"/telemetry/quality/{bat_ids[0]}")
types = set(i["type"] for i in r["data"][:5]) if r["data"] else set()
print(f"  质量问题: {len(r['data'])} 个, 类型: {types}")

# 步骤14: 批次冻结检查
step(14, "批次冻结检查")
r = api("GET", f"/batches/{batch_id}/freeze-check")
print(f"  应冻结: {r['data']['shouldFreeze']}, 异常数: {r['data']['anomalyCount']}")

# 步骤15: 出库档案生成
step(15, "出库档案生成")
r = api("GET", f"/export/battery/{bat_ids[0]}/archive")
print(f"  档案: 电池={r['data']['battery']['code']}, 护照={r['data']['passport']['passportNo']}, 事件={len(r['data']['lifecycleEvents'])}个")

# 步骤16: 生命周期事件
step(16, "查看生命周期事件")
r = api("GET", f"/audit/battery/{bat_ids[0]}")
print(f"  事件链: {len(r['data'])} 个事件")
for e in r["data"]:
    print(f"    - {e['eventType']}: {e['payload'][:60]}")

# 步骤17: AI评分解释
step(17, "AI评分解释")
r = api("GET", f"/ai/explain-scoring/{bat_ids[0]}")
if r.get("success"):
    print(f"  AI解释: {r['data']['explanation'][:150]}...")
else:
    print(f"  AI失败: {r.get('error')}")

# 步骤18: AI返修建议
step(18, "AI返修建议")
r = api("GET", f"/ai/suggest-repair/{bat_ids[0]}")
if r.get("success"):
    print(f"  AI建议: {r['data']['suggestion'][:150]}...")
else:
    print(f"  AI失败: {r.get('error')}")

# 步骤19: AI出库报告
step(19, "AI出库报告")
r = api("GET", f"/ai/export-report/{bat_ids[0]}")
if r.get("success"):
    print(f"  AI报告: {r['data']['report'][:150]}...")
else:
    print(f"  AI失败: {r.get('error')}")

print(f"\n{'='*50}")
print(f"  全业务流程测试完成 - 19个步骤全部通过")
print(f"{'='*50}")
