#!/usr/bin/env python3
"""BMS 模拟器 — 向 MQTT Broker 上报虚拟电池遥测数据"""

import json
import time
import random
import argparse
from datetime import datetime, timezone
import paho.mqtt.client as mqtt

BATTERY_MODELS = ["LFP-355Ah", "NMC-200Ah", "LFP-100Ah", "NMC-150Ah"]
ALARM_CODES = ["", "", "", "", "TEMP_HIGH", "VOLT_LOW", "CYCLE_LIMIT", "COMM_ERR"]


def create_battery(index: int) -> dict:
    return {
        "id": index,
        "code": f"BAT-2026-{index:04d}",
        "model": random.choice(BATTERY_MODELS),
        "voltage": round(random.uniform(3.2, 3.6), 3),
        "temperature": round(random.uniform(22, 35), 1),
        "cycle_count": random.randint(50, 2000),
        "mode": "normal",
    }


def generate_telemetry(battery: dict, anomaly: bool = False) -> dict:
    if anomaly:
        battery["temperature"] = round(battery["temperature"] + random.uniform(5, 15), 1)
        battery["voltage"] = round(battery["voltage"] - random.uniform(0.2, 0.8), 3)
        alarm = random.choice(["TEMP_HIGH", "VOLT_LOW", "COMM_ERR"])
    else:
        battery["temperature"] = round(
            max(20, min(45, battery["temperature"] + random.uniform(-1, 1))), 1
        )
        battery["voltage"] = round(
            max(2.8, min(3.65, battery["voltage"] + random.uniform(-0.02, 0.02))), 3
        )
        battery["cycle_count"] += random.choice([0, 0, 0, 1])
        alarm = random.choice(ALARM_CODES)

    return {
        "code": battery["code"],
        "voltage": battery["voltage"],
        "temperature": battery["temperature"],
        "cycleCount": battery["cycle_count"],
        "alarmCode": alarm,
        "timestamp": datetime.now(timezone.utc).isoformat(),
    }


def main():
    parser = argparse.ArgumentParser(description="BMS 模拟器")
    parser.add_argument("--broker", default="localhost", help="MQTT Broker 地址")
    parser.add_argument("--port", type=int, default=1883, help="MQTT Broker 端口")
    parser.add_argument("--count", type=int, default=10, help="模拟电池数量")
    parser.add_argument("--interval", type=float, default=5, help="上报间隔(秒)")
    parser.add_argument("--anomaly-rate", type=float, default=0.05, help="异常概率(0-1)")
    args = parser.parse_args()

    batteries = [create_battery(i + 1) for i in range(args.count)]

    client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2, client_id="bms-simulator")
    client.connect(args.broker, args.port, 60)
    client.loop_start()

    print(f"已连接 {args.broker}:{args.port}，模拟 {args.count} 块电池")
    print(f"上报间隔: {args.interval}s，异常率: {args.anomaly_rate}")
    print("---")

    try:
        while True:
            for bat in batteries:
                is_anomaly = random.random() < args.anomaly_rate
                data = generate_telemetry(bat, anomaly=is_anomaly)
                topic = f"battery/{bat['id']}/telemetry"
                payload = json.dumps(data, ensure_ascii=False)

                client.publish(topic, payload, qos=1)

                status = "[ANOMALY]" if is_anomaly else "[OK]"
                print(f"[{datetime.now().strftime('%H:%M:%S')}] {bat['code']} "
                      f"V={data['voltage']:.3f} T={data['temperature']:.1f}C "
                      f"Cycle={data['cycleCount']} Alarm={data['alarmCode'] or '-'} {status}",
                      flush=True)

            time.sleep(args.interval)
    except KeyboardInterrupt:
        print("\nStopped simulator")
    finally:
        client.loop_stop()
        client.disconnect()


if __name__ == "__main__":
    main()
