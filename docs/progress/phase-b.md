# 阶段 B 进度：遥测接入、评分引擎与批次冻结

## 状态：已完成

## 完成内容

### B1: 后端遥测接入层
- TelemetryEvent 实体（时序数据）
- DeviceShadow 记录（Redis 设备影子）
- MqttConfig：条件激活（mqtt.enabled 属性）
- MqttTelemetryHandler：解析 battery/{id}/telemetry 主题
- DeviceShadowService：Redis 设备影子 + 风险等级计算
- TelemetryService：数据接入、最近查询、时间范围查询
- TelemetryController：recent、time-range、shadow 端点
- 所有组件在 MQTT/Redis 不可用时优雅降级
- 提交：`feat(telemetry): implement MQTT ingestion and device shadow`

### B2: BMS 模拟器
- Python 脚本，paho-mqtt 模拟 10+ 块电池
- 正常模式：电压/温度缓慢漂移
- 异常模式：温度飙升、电压骤降、告警注入
- 可配置：broker、count、interval、anomaly-rate
- 提交：`feat(scripts): add BMS simulator with normal and anomaly modes`

### B3: 评分规则引擎
- ScoringRule 实体（JSON 条件表达式）
- ScoringRecord 实体（支持人工覆盖）
- ScoringConclusion 枚举（转售/翻修/梯次利用/报废/人工复核）
- RiskLevel 枚举（LOW/MEDIUM/HIGH/CRITICAL）
- ScoringService：规则评估、结论确定
- ScoringController：评分触发、历史、覆盖、规则 CRUD
- 规则支持温度/电压/循环次数比较
- 提交：`feat(scoring): implement configurable scoring rule engine`

### B4: 批次冻结逻辑
- BatchFreezeService：检查批次异常数、自动冻结
- BatchFreezeController：freeze-check 和 auto-freeze 端点
- 冻结触发条件：2+ 块电池温度 > 50°C 或 CRITICAL 评分
- 提交：`feat(freeze): implement batch freeze check and auto-freeze logic`

### B5: 后端测试
- ScoringServiceTest（3 个测试）：无规则命中、规则命中、评分覆盖
- 全部 12 个测试通过
- 提交：`test: add scoring service tests`

### B6+B7: 前端 Vue 实现
- ScoringRules.vue：规则列表、创建弹窗（条件构建器）
- 评分规则路由和侧边栏菜单
- 提交：`feat(frontend): add scoring rules page and update sidebar`

## 验证结果

- 后端编译通过
- 全部 12 个测试通过
- 前端构建通过（5.77s）
