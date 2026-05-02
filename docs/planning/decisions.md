# 技术决策记录

## 2026-05-02 技术选型

| # | 决策 | 原因 |
|---|------|------|
| 1 | Spring Boot 3.x + JDK 21 | 企业级最成熟，JPA 适合复杂业务实体建模 |
| 2 | Spring Data JPA（非 MyBatis-Plus） | 面向对象建模更清晰，状态机更适合 JPA |
| 3 | PostgreSQL 16 业务库 | 云服务器已有镜像，功能丰富 |
| 4 | TimescaleDB 2.26.3-pg16 时序库 | 复用 PostgreSQL 生态，减少运维复杂度 |
| 5 | Redis 7.4 缓存/设备影子 | 云服务器已有镜像，轻量高效 |
| 6 | Mosquitto 2 MQTT Broker | 1.6GB 内存限制，Mosquitto 比 EMQX 更轻量 |
| 7 | MinIO 对象存储 | 云服务器已有镜像，S3 兼容 |
| 8 | Vue 3 + Naive UI 前端 | Naive UI 设计感强，TypeScript 友好 |
| 9 | 单仓库架构 | 学习项目，降低复杂度 |
| 10 | 规则引擎用 JSON 条件 + 版本管理 | 运营可配但不做 Drools 级别重量级引擎 |
| 11 | Python 写 BMS 模拟器 | 快速开发，paho-mqtt 库成熟 |
| 12 | HTML 原型先行 | 用户确认原型后才写 Vue |
