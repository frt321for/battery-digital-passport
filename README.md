# 退役电池数字护照与翻新流转平台

> Battery Digital Passport & Refurbishment Circulation Platform

退役电池全生命周期管理平台，以"数字护照 + 流转状态机 + 审计证据"为核心，覆盖入库登记、检测评分、返修复测、出库导出完整业务闭环。

## 功能概览

| 模块 | 功能 |
|------|------|
| 总览看板 | 库存统计、风险资产、冻结批次、待处理工单、库存分布图、出库趋势图 |
| 电池包管理 | CRUD、状态筛选、搜索、详情页（护照+遥测+评分+事件链） |
| 批次管理 | 创建批次、冻结/解冻、批量评分、批量导出 |
| 批量导入 | CSV文件上传批量创建电池包 |
| QR码绑定 | 为电池包绑定二维码标识 |
| 评分规则 | 规则CRUD、版本管理、条件配置（字段+运算符+阈值+风险等级） |
| 评分引擎 | 自动评分、人工覆盖、状态机前置校验 |
| 工单系统 | 返修/复测/封存/报废/出库检查/异常调查，完整状态流转 |
| 检测录入 | 人工检测记录、附件上传、复测标记 |
| 护照导出 | 出库/审计/售后三种场景，JSON/TXT/CSV格式 |
| AI报告 | 评分解释、返修建议、出库报告，人工确认后归档 |
| 鉴权 | JWT认证、7角色RBAC（管理员/操作员/质检员/运营主管/维修/销售/审计） |

## 技术栈

| 层 | 选型 | 版本 |
|---|------|------|
| 后端框架 | Spring Boot | 3.4.5 |
| JDK | OpenJDK | 21 LTS |
| ORM | Spring Data JPA + Hibernate | Managed |
| 构建 | Maven | 3.9.9 |
| 业务库 | PostgreSQL | 16 (Alpine) |
| 时序库 | TimescaleDB | 2.26.3-pg16 |
| 缓存 | Redis | 7.4 (Alpine) |
| MQTT | Mosquitto | 2 |
| 对象存储 | MinIO | latest |
| 前端框架 | Vue 3 + TypeScript | latest |
| UI库 | Naive UI | latest |
| 状态管理 | Pinia | latest |
| 构建工具 | Vite | latest |
| 包管理 | pnpm | 10.33 |
| AI | DeepSeek-V3.2 (ModelScope) | - |

## 项目结构

```
├── docker/                  # Docker Compose 基础设施
├── docs/
│   ├── planning/            # 需求、架构、决策、阶段规划
│   └── progress/            # 各阶段进度记录
├── prototypes/              # HTML原型（Vue实现前的确认稿）
├── scripts/
│   ├── bms-simulator/       # Python BMS模拟器
│   └── test-flow.py         # 全业务流程E2E测试
├── src/
│   ├── backend/             # Spring Boot 后端
│   │   ├── src/main/java/com/battery/passport/
│   │   │   ├── api/         # REST Controller
│   │   │   ├── config/      # 配置（JWT, MQTT, Redis, MinIO, Security）
│   │   │   ├── domain/      # JPA实体
│   │   │   ├── repository/  # 数据访问层
│   │   │   └── service/     # 业务逻辑层
│   │   └── src/main/resources/application.yml
│   └── frontend/            # Vue 3 前端
│       └── src/
│           ├── api/         # API调用层
│           ├── components/  # 通用组件
│           ├── router/      # 路由配置
│           ├── stores/      # Pinia状态
│           ├── utils/       # 工具函数
│           └── views/       # 页面视图（17个）
└── tests/                   # 测试文件
```

## 快速开始

### 前置条件

- JDK 21+
- Maven 3.9+
- Node.js 18+
- pnpm 10+
- 云服务器（运行Docker容器：PostgreSQL, Redis, MinIO, Mosquitto）

### 1. 启动基础设施

云服务器上运行Docker容器：

```bash
cd docker
docker compose up -d
```

### 2. 建立SSH隧道

本地开发机连接云服务器：

```bash
ssh -L 15432:localhost:5432 -L 16379:localhost:6379 -L 11883:localhost:1883 -L 19000:localhost:9000 user@your-server
```

### 3. 配置环境变量

复制并编辑环境变量：

```bash
cp .env.example .env
# 编辑 .env 填入实际密码和API Key
```

### 4. 启动后端

```bash
cd src/backend
mvn spring-boot:run
```

后端运行在 http://localhost:8080

### 5. 启动前端

```bash
cd src/frontend
pnpm install
pnpm dev
```

前端运行在 http://localhost:5173

### 6. 登录

使用演示账号登录：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 操作员 | operator | operator123 |
| 质检员 | inspector | inspector123 |
| 运营主管 | supervisor | super123 |
| 维修 | technician | tech123 |
| 销售 | sales | sales123 |
| 审计 | auditor | audit123 |

## 业务流程

```
入库登记 → 数字护照初始化 → 遥测/检测数据采集 → 评分初判
    → 人工复核 → 返修/复测/封存/报废/出库 → 审计导出
```

### 状态机

电池包状态流转：

```
待入库 → 已入库 → 待检测 → 已检测 → 待评分 → 待复核
    → 待返修/待封存/待报废/待出库 → 处理中
    → 已出库/已报废/已封存
```

工单状态流转：

```
待分派 → 处理中 → 待复核 → 已完成/已驳回
```

## 环境变量说明

| 变量 | 说明 | 示例 |
|------|------|------|
| DB_HOST | 数据库主机 | localhost |
| DB_PORT | 数据库端口（SSH隧道） | 15432 |
| DB_NAME | 数据库名 | battery_passport |
| DB_USER | 数据库用户 | bp_admin |
| DB_PASSWORD | 数据库密码 | - |
| REDIS_HOST | Redis主机 | localhost |
| REDIS_PORT | Redis端口（SSH隧道） | 16379 |
| MQTT_BROKER_URL | MQTT Broker地址 | tcp://localhost:11883 |
| MINIO_ENDPOINT | MinIO地址 | http://localhost:19000 |
| AI_BASE_URL | AI API地址 | https://api-inference.modelscope.cn/v1 |
| AI_API_KEY | AI API密钥 | - |
| AI_MODEL | AI模型名称 | deepseek-ai/DeepSeek-V3.2 |
| JWT_SECRET | JWT签名密钥 | 至少32字节 |

## API概览

| 模块 | 端点 | 说明 |
|------|------|------|
| 认证 | POST /api/auth/login | JWT登录 |
| 电池包 | GET/POST /api/batteries | CRUD |
| 批次 | GET/POST /api/batches | CRUD |
| 批次导入 | POST /api/batches/import | CSV批量导入 |
| 护照 | GET /api/passports/by-battery/{id} | 查询护照 |
| 评分 | POST /api/scoring/battery/{id}/score | 触发评分 |
| 评分规则 | GET/POST /api/scoring/rules | 规则管理 |
| 工单 | GET/POST /api/workorders | CRUD |
| 工单流转 | POST /api/workorders/{id}/transition | 状态变更 |
| 检测 | POST /api/inspections | 提交检测记录 |
| 遥测 | GET /api/telemetry/battery/{id}/recent | 查询遥测 |
| 导出 | GET /api/export/battery/{id}/archive | 导出档案 |
| AI | GET /api/ai/explain-scoring/{id} | 评分解释 |
| AI归档 | POST /api/ai/archive-report | 归档AI报告 |
| 审计 | GET /api/audit/battery/{id} | 事件链 |

## 部署架构

```
云服务器 (aliyun2738)
├── PostgreSQL 16 (端口 5432)
├── TimescaleDB (端口 5433)
├── Redis 7.4 (端口 6379)
├── Mosquitto 2 (端口 1883)
└── MinIO (端口 9000/9001)

本地开发机 (Windows 11)
├── Spring Boot (端口 8080) ← SSH隧道连接云服务
└── Vue 3 + Vite (端口 5173) ← 代理到后端8080
```

## 许可证

学习项目，仅供个人学习和参考。
