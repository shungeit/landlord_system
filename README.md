# 智慧房东 · 房屋租赁管理系统

一套面向中小房东的房屋租赁管理系统，提供房源管理、水电抄表、账单核算、合同租客管理以及租客自助查询等功能。系统分为**房东（管理员）端**和**租客端**两套界面，前后端分离部署，开箱即用。

> 仓库根目录下的 `智慧房东V3.html` 是早期的单文件 HTML 原型，正式版本为 `backend/` + `frontend/` 的前后端分离架构。

## 功能特性

### 房东（ADMIN）端
- **数据概览**：房间总数 / 已租 / 空置统计，已收 / 未收金额，按日期区间汇总房租、水费、电费及合计，近 6 个月收入图表，待办事项（本月未抄表 / 未收款房间）。
- **房源管理**：新增、编辑、删除房间，支持自定义房号（如 `101`、`A-201`）与楼栋分组，房间状态分为空置 / 已租。
- **入住 / 退租**：办理入住时录入租客信息、租金、押金、租期、起始水电读数，系统自动生成租期到期日，并自动为租客创建登录账号（用户名=手机号，初始密码=身份证后 6 位，无身份证则为 `123456`）。退租后自动清空租客信息并恢复空置状态。
- **水电抄表与账单**：录入本月水电读数，系统按 `用量 = 本月读数 - 上次读数` 自动计算水费、电费（单价取自系统设置），叠加房租生成账单，并回写房间最新读数。账单支持手动修改、删除、收款状态切换、导出 CSV（含 UTF-8 BOM，Excel 直接打开不乱码）。
- **合同租客管理**：上传房间 / 合同照片，标记合同签订状态及签订日期。
- **用户管理**：创建、编辑、删除房东与租客账号，分配角色及关联房间。
- **系统设置**：配置水费、电费单价；修改自己的用户名和密码。

### 租客（TENANT）端
- **我的首页**：查看自己房间的概况。
- **我的合同**：查看本人租约信息与合同状态。
- **我的账单**：查看本人房间的历史账单与收款状态。

> 租客登录后接口自动按其 `roomId` 过滤数据，只能看到与自己房间相关的房源与账单。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.2、Spring Security、Spring Data JPA、JWT (jjwt 0.12)、Lombok |
| 数据库 | MySQL 5.7 |
| 前端 | Vue 3、Vue Router、Pinia、Axios、Chart.js、Vite |
| 部署 | Docker、Docker Compose、Nginx |

## 系统架构

```
浏览器
  │
  ├── 前端 (Vue 3 + Nginx)  端口 81 → 容器 80
  │       │  /api/、/uploads/ 反向代理
  │       ▼
  └── 后端 (Spring Boot)    端口 8081 → 容器 8080
          │  JPA
          ▼
        MySQL 5.7           端口 3307 → 容器 3306
```

- 认证采用无状态 JWT：登录获取 token，前端存于 `localStorage`，请求时通过 `Authorization: Bearer <token>` 携带，后端 `JwtAuthFilter` 校验并注入角色权限。
- 房间照片等上传文件保存在后端 `upload.path` 目录，并通过 `/uploads/**` 静态资源映射对外提供。

## 快速开始（Docker Compose）

需安装 Docker 与 Docker Compose。在项目根目录执行：

```bash
docker compose up -d --build
```

启动后访问：

- 前端页面：http://localhost:81
- 后端接口：http://localhost:8081/api
- MySQL：localhost:3307（库名 `landlord_db`，用户 `landlord` / `landlord123`）

**默认管理员账号**（首次启动由 `DataInitializer` 自动创建）：

| 用户名 | 密码 |
| --- | --- |
| `admin` | `admin123` |

> 系统初始化时还会写入默认水电单价：水 `5.50` 元、电 `0.65` 元，可在「系统设置」中修改。

停止并清理：

```bash
docker compose down          # 停止容器
docker compose down -v       # 同时删除数据卷（数据库与上传文件）
```

## 本地开发

### 后端

需要 JDK 17、Maven，以及一个可用的 MySQL（默认连接 `localhost:3307/landlord_db`）。

```bash
cd backend
mvn spring-boot:run
```

可通过环境变量覆盖默认配置（见 `application.yml`）：

| 环境变量 | 说明 | 默认值 |
| --- | --- | --- |
| `SPRING_DATASOURCE_URL` | 数据库连接串 | `jdbc:mysql://localhost:3307/landlord_db?...` |
| `SPRING_DATASOURCE_USERNAME` | 数据库用户名 | `landlord` |
| `SPRING_DATASOURCE_PASSWORD` | 数据库密码 | `landlord123` |
| `UPLOAD_PATH` | 上传文件保存目录 | `/app/uploads` |

> JWT 密钥与有效期、上传大小限制等也在 `backend/src/main/resources/application.yml` 中配置（默认 token 有效期 24 小时，上传上限 20MB）。

### 前端

需要 Node.js 18+。

```bash
cd frontend
npm install
npm run dev
```

开发服务器默认将 `/api` 与 `/uploads` 代理到 `http://localhost:8081`（见 `vite.config.js`）。生产构建：

```bash
npm run build      # 产物输出到 dist/
```

## API 概览

所有接口以 `/api` 为前缀，除 `/api/auth/**` 与 `/uploads/**` 外均需 JWT 认证。

| 模块 | 路径 | 说明 |
| --- | --- | --- |
| 认证 | `POST /api/auth/login` | 登录获取 token |
| 认证 | `POST /api/auth/change-password` | 修改密码 |
| 认证 | `POST /api/auth/change-username` | 修改用户名 |
| 房源 | `GET/POST /api/rooms`、`PUT/DELETE /api/rooms/{id}` | 房间增删改查 |
| 房源 | `POST /api/rooms/{id}/checkin`、`/checkout`、`/sign-contract`、`/photo` | 入住 / 退租 / 签约 / 上传照片 |
| 账单 | `GET/POST /api/bills`、`PUT/DELETE /api/bills/{id}` | 账单管理（按日期区间查询） |
| 账单 | `PUT /api/bills/{id}/toggle-pay`、`GET /api/bills/export` | 切换收款状态 / 导出 CSV |
| 用户 | `GET/POST /api/users`、`PUT/DELETE /api/users/{id}` | 用户管理 |
| 设置 | `GET/PUT /api/settings` | 水电单价设置 |
| 概览 | `GET /api/dashboard` | 仪表盘统计数据 |

## 数据模型

- **User**：用户（`ADMIN` / `TENANT`），租客通过 `roomId` 关联房间。
- **Room**：房间，主键为自定义房号，记录楼栋、状态、租客信息、租金、押金、租期、水电读数、合同状态等。
- **Bill**：账单，记录某房间某次抄表的水电用量、费用、房租、合计与收款状态。
- **SystemSettings**：单行配置（id=1），存储水费、电费单价。

数据库表由 JPA `ddl-auto: update` 自动创建与维护。

## 安全说明

本仓库中的默认密码、JWT 密钥及数据库口令仅用于开发演示，**生产环境部署前请务必修改**：

- 修改 `admin` 默认密码及数据库账号口令；
- 替换 `application.yml` 中的 `jwt.secret`；
- 通过环境变量注入敏感配置，不要使用代码中的默认值。

## 许可证

本项目基于 [Apache License 2.0](./LICENSE) 开源。
