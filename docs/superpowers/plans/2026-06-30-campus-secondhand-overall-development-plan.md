# 校园二手交易平台总体开发计划

> **给后续 agentic 开发者：** 这是总体主计划。进入编码前，应继续使用 `superpowers:writing-plans` 将它拆成分模块实施计划；实际执行时使用 `superpowers:subagent-driven-development` 或 `superpowers:executing-plans` 按任务推进。

**目标：** 开发一个可本地部署、可课程答辩演示的校园二手交易信息撮合平台，覆盖注册登录、商品发布/浏览/搜索、图片本地上传、收藏、私信、DeepSeek 辅助生成与审核、管理员审核与举报处理。

**架构：** 前端使用 React + Vite，所有请求统一进入 API Gateway；后端按 Spring Boot 多服务拆分，服务之间只能通过 HTTP API 调用。MySQL 保存业务数据，本地磁盘保存图片并通过 Nginx 或文件服务暴露访问，Redis 可选，DeepSeek API 只由 ai-service 统一调用。

**技术栈：** React、Vite、TypeScript、shadcn/ui、Framer Motion、Java Spring Boot、Spring Security、MyBatis-Plus、MySQL、可选 Redis、本地文件存储、Nginx、DeepSeek API。

---

## 1. 输入文档依据

- `campus_secondhand_requirements_final.docx`：需求范围、角色、P0/P1/P2 优先级、两周开发目标和本期不做内容。
- `校园二手交易平台_最终架构文档.docx`：本地部署、多服务 API 化、网关入口、服务边界、文件存储和安全原则。
- `校园二手交易平台_最终接口文档.docx`：`/api/v1/**`、`/internal/v1/**`、JWT、统一响应、错误码、接口清单、AI 审核状态机。
- `校园二手交易平台_最终数据库文档.docx`：服务归属表、枚举值、商品状态流转、会话规则、建表顺序。
- `校园二手交易平台_详细文件树.md`：目标项目目录、前端页面/API 封装、后端服务模块、SQL、脚本和 uploads 目录。

## 2. 总体范围决策

1. 以后端更细粒度拆分为准：`api-gateway`、`auth-service`、`user-service`、`product-service`、`file-service`、`ai-service`、`message-service`、`favorite-service`、`report-service`、`admin-service`。
2. 全部服务本地部署。开发阶段端口按文件树规划：前端 `5173`，网关 `8080`，服务 `8101-8109`，MySQL `3306`，Redis `6379` 可选。
3. 第一优先级是 P0 主链路：注册登录、JWT、商品发布/编辑/列表/详情/搜索/下架/已售、本地图片上传、基础前端页面。
4. 私信先按需求文档采用轮询或手动刷新；接口文档中的 WebSocket 作为稳定后的增强项。
5. 本期不做支付、担保、物流、评价体系、信用分、第三方登录、图片识别审核、Elasticsearch、完整移动端 App。

## 3. 模块职责

| 模块 | 核心职责 | 主要数据 |
| --- | --- | --- |
| frontend | 路由、页面、API client、登录态、商品浏览/发布、收藏、私信、个人中心、管理后台 | JWT 与少量浏览器状态 |
| api-gateway | CORS、请求日志、JWT 校验、路由转发、用户上下文透传 | 不保存业务表 |
| common-core | 统一响应、错误码、异常、常量、基础 DTO、工具类 | 不保存业务表 |
| auth-service | 验证码、注册、登录、登出、Token 黑名单 | `auth_verification_code`、`auth_token_blacklist`，通过 user-service 查询用户 |
| user-service | 用户资料、账号状态、公开用户信息、内部用户接口 | `user_account` |
| product-service | 分类、商品 CRUD、状态流转、搜索、AI 审核编排 | `product_category`、`product`、`product_image`、`product_audit_log` |
| file-service | 图片校验、UUID 命名、本地保存、文件信息查询 | `file_record`、本地 `uploads/` |
| ai-service | DeepSeek 描述生成、文本审核、调用日志 | `ai_generate_log`、`ai_audit_log` |
| message-service | 会话创建、消息发送/列表/已读、未读数 | `conversation`、`message_record` |
| favorite-service | 收藏、取消收藏、收藏列表 | `favorite` |
| report-service | 提交举报、我的举报记录 | `report` |
| admin-service | 商品审核/下架、用户封禁/解封、举报处理、操作日志 | `admin_operation_log`，跨服务数据通过 HTTP 获取 |

## 4. 开发阶段

### 阶段 0：基础设施、项目骨架与数据库

**目标：** 建出与文件树一致的可启动项目，并完成 MySQL 结构与演示数据初始化。

**任务：**
- 创建根目录：`frontend/`、`backend/`、`sql/`、`scripts/`、`uploads/`、`docs/`、`nginx/`。
- 创建后端 Maven 父工程和所有服务子模块。
- 完成 `common-core`：`Result`、`ResultCode`、`BusinessException`、全局错误码、安全常量、基础 DTO。
- 为每个服务建立 Spring Boot 启动类和 `application-dev.yml`。
- 创建前端 Vite React TypeScript 项目，完成路由壳、Axios 封装、token 工具、基础布局。
- 配置 `.env.development` 指向 `http://localhost:8080/api/v1`。
- 编写 `01_create_database.sql`、`02_create_tables.sql`、`03_insert_mock_data.sql`、`04_update_indexes.sql`。
- 建立表：`user_account`、`auth_token_blacklist`、`auth_verification_code`、`product_category`、`product`、`product_image`、`product_audit_log`、`file_record`、`ai_generate_log`、`ai_audit_log`、`conversation`、`message_record`、`favorite`、`report`、`admin_operation_log`。
- 初始化分类：`DIGITAL`、`BOOK`、`DAILY`、`CLOTHING`、`SPORT`、`BEAUTY`、`OTHER`。
- 初始化一个管理员、多个普通用户、若干商品、默认头像和演示图片。

**验收：**
- 所有后端服务能独立启动。
- 前端能在 `5173` 启动。
- Gateway 至少能暴露健康检查并转发一个测试接口。
- 空库执行脚本后可得到完整结构和演示数据。
- 各服务能连接 MySQL。
- 演示数据覆盖浏览、登录、发布、收藏、私信、举报和管理审核。

### 阶段 1：网关、认证与用户

**目标：** 打通登录、JWT、用户上下文和个人资料主链路。

**任务：**
- Gateway 完成 `/api/v1/auth/**`、`/api/v1/users/**` 基础转发。
- 实现公开接口：发送验证码、注册、登录。
- 实现登录后接口：当前用户、登出、修改个人资料。
- 实现公开用户信息接口：`GET /api/v1/users/{userId}`。
- 实现 user-service 内部接口，供 auth/product/message/report/admin 调用。
- 密码使用 BCrypt，JWT 设置过期时间，登出写入 Token 黑名单。
- 前端完成登录页、注册页、登录态 store、路由守卫、Header 用户入口。

**验收：**
- 新用户可注册、登录、获取当前用户、修改资料、登出。
- 无效或过期 JWT 被拒绝。
- 普通用户和管理员角色可被正确区分。

### 阶段 2：文件与商品 MVP

**目标：** 完成平台最核心的二手商品浏览与发布体验。

**任务：**
- 实现 `POST /api/v1/files/upload`：5MB 限制、jpg/jpeg/png/webp 白名单、MIME 校验、UUID 文件名、`product/avatar` 类型、保存到本地 `uploads/`。
- 实现 `GET /api/v1/files/info`。
- 实现 `GET /api/v1/categories`。
- 实现商品列表、详情、发布、编辑、下架、标记已售。
- 商品列表支持分页、关键词、分类、价格区间、状态、排序，搜索本期用 MySQL LIKE。
- 发布/编辑商品时校验图片 URL；AI 服务完成前先用本地审核适配器，之后接入 ai-service。
- 前端完成首页/列表、搜索栏、商品卡片、详情、图片上传、发布表单、编辑表单、卖家操作。

**验收：**
- 游客可浏览分类、商品列表和商品详情。
- 登录用户可上传图片、发布商品、编辑自己的商品、下架商品、标记已售。
- 非商品 owner 不能编辑、下架或标记他人商品。

### 阶段 3：收藏、个人中心与私信

**目标：** 完成买卖双方联系和用户留存功能。

**任务：**
- 实现收藏接口：收藏、取消收藏、我的收藏。
- 前端完成收藏按钮、收藏列表、商品卡片收藏状态。
- 实现会话接口：创建/获取会话、会话列表、消息列表、发送消息、标记已读。
- message-service 通过 HTTP 调 user-service 和 product-service 校验用户、卖家和商品。
- 未读数先用数据库查询实现，Redis 作为后续优化。
- 前端完成会话列表、消息详情、聊天气泡、输入框、已读状态、手动刷新或轮询。
- 个人中心展示用户资料、发布商品、收藏商品。

**验收：**
- 买家可从商品详情联系卖家，发送文字消息并查看历史。
- 用户可收藏/取消收藏商品，并在个人中心查看收藏。
- 私信未读数和已读状态基本可用。

### 阶段 4：DeepSeek AI 集成

**目标：** 加入 AI 辅助发布和审核，但不让 AI 异常阻塞主流程。

**任务：**
- ai-service 实现 `POST /api/v1/ai/generate-description`。
- ai-service 实现 `POST /api/v1/ai/audit-content`。
- 生成日志写入 `ai_generate_log`，审核日志写入 `ai_audit_log`。
- DeepSeek API Key 只放本地环境变量或未提交的配置文件。
- 设置超时，第三方失败映射为 `502` 或审核结果 `ERROR`。
- product-service 发布/编辑接入审核状态机：
  - `PASS` -> `ON_SALE`
  - `MANUAL_REVIEW` -> `PENDING_REVIEW`
  - `REJECT` -> `REJECTED`
  - `ERROR` -> `PENDING_REVIEW`
- 发布/编辑页加入 AI 生成按钮，生成结果必须可编辑后再提交。

**验收：**
- 用户可根据关键词、分类、成色和价格生成标题/描述草稿。
- 商品发布会记录审核结果，并按状态机更新商品状态。
- AI 调用失败时商品进入人工审核，不导致发布接口崩溃。

### 阶段 5：举报与管理后台

**目标：** 提供课程项目完整演示所需的审核闭环。

**任务：**
- 实现举报接口：提交举报、我的举报记录。
- 实现管理员商品列表、审核通过、审核拒绝、管理员下架。
- 实现管理员用户列表、封禁、解封。
- 实现管理员举报列表、举报处理。
- 管理员操作写入 `admin_operation_log`。
- 前端完成管理后台：Dashboard、商品管理、用户管理、举报管理。
- 普通用户隐藏后台入口，并在 Gateway 与服务层同时阻断后台接口。

**验收：**
- 管理员可处理待审核商品、下架违规商品、封禁/解封用户、处理举报。
- 用户端能看到商品状态变化。
- 普通用户无法访问管理后台页面和接口。

### 阶段 6：联调、部署与答辩准备

**目标：** 将各模块收敛为稳定的本地演示系统。

**任务：**
- 编写 `start-all`、`stop-all`、`init-database` 脚本。
- 增加可选 `docker-compose.yml`，仅用于本地 MySQL/Redis。
- 增加 Nginx 配置：托管前端 `dist`，`/api` 代理到 Gateway `8080`，`/uploads` 映射本地图片目录。
- 编写 README：环境变量、端口、启动顺序、开发模式、演示模式、已知可选项。
- 编写接口 smoke test，覆盖 auth、product、file、ai、favorite、message、report、admin。
- 做前端构建检查和浏览器主流程演练：浏览、登录、上传、发布、收藏、私信、管理员审核。
- 增加 MySQL 和 `uploads/` 备份说明。

**验收：**
- 干净环境可初始化数据库、启动服务、启动前端并完成主演示流程。
- Nginx 演示部署能访问前端、接口和上传图片。
- README 足够支持同学或老师复现运行。

## 5. 两周建议排期

| 时间 | 重点 | 交付物 |
| --- | --- | --- |
| Day 1-2 | 阶段 0：基础设施、项目骨架与数据库 | 前后端目录、Maven 父工程、服务壳、前端壳、SQL、演示数据、Gateway 基础 |
| Day 3 | 认证与用户后端 | 注册、登录、JWT、当前用户、资料接口 |
| Day 4 | 认证前端与文件服务 | 登录/注册 UI、路由守卫、图片上传 |
| Day 5 | 商品后端 | 分类、列表、详情、发布、编辑、下架、已售 |
| Day 6 | 商品前端 | 首页、列表、详情、发布、编辑页面 |
| Day 7 | MVP 加固 | 权限、上传边界、演示数据、第一次完整商品流 |
| Day 8 | 收藏与个人中心 | 收藏接口/UI、个人中心、发布/收藏列表 |
| Day 9 | 私信 | 会话/消息后端、聊天 UI |
| Day 10 | AI 服务 | DeepSeek 生成/审核接口和日志 |
| Day 11 | AI 与商品集成 | 审核状态机、AI 生成 UI |
| Day 12 | 举报与管理后端 | 举报、商品审核、用户管理接口 |
| Day 13 | 管理前端与系统修复 | 后台页面、状态处理、烟测修复 |
| Day 14 | 部署与答辩 | Nginx、启动脚本、README、演示脚本 |

## 6. 测试策略

- 后端单元测试：Service 校验、状态流转、权限判断、上传校验、AI 结果映射。
- 后端接口测试：每组公开 API、内部 API 的 `X-Internal-Token`、JWT 缺失/过期/角色不足。
- 数据库测试：空库初始化、唯一约束、会话重复联系规则、商品搜索索引。
- 前端测试：Axios token 注入、路由守卫、商品表单校验、管理员入口显示。
- 集成烟测：注册登录、上传图片、发布商品、浏览搜索、收藏、私信、举报、管理员审核/拒绝/下架/封禁/解封。
- 部署烟测：Nginx 可访问前端，`/api` 到 Gateway，`/uploads` 可访问本地图片。

## 7. 依赖顺序

1. 阶段 0 的 `common-core`、SQL、Gateway 基础必须最先完成。
2. `auth-service` 依赖 `user-service` 的内部创建/查询用户接口。
3. `product-service` 依赖 `user-service`、`file-service`，后续依赖 `ai-service`。
4. `favorite-service` 依赖 `user-service` 和 `product-service`。
5. `message-service` 依赖 `user-service` 和 `product-service`。
6. `report-service` 依赖 `user-service`、`product-service`、`message-service`。
7. `admin-service` 依赖 `user-service`、`product-service`、`report-service`。
8. 前端可以并行搭页面和 API client，但页面完工应跟随后端接口稳定。

## 8. 主要风险与处理

| 风险 | 影响 | 处理方式 |
| --- | --- | --- |
| 两周内服务数量较多 | 启动和联调成本高 | 服务模板保持一致，不引入注册中心，Redis 后置 |
| 架构文档和接口文档服务拆分略有差异 | 计划口径不一致 | 以最终接口文档和详细文件树为准 |
| DeepSeek Key 缺失或接口不稳定 | 商品发布可能被阻塞 | 实现本地 fallback，AI 异常进入人工审核 |
| Windows/Linux 上传路径差异 | 图片访问失效 | 上传根目录可配置，统一返回 `/uploads/**` |
| 跨服务 HTTP 调用失败点多 | 集成复杂 | 早建内部 client，统一超时和错误转换 |
| 管理后台范围后期膨胀 | 影响交付 | 先做商品审核、用户状态、举报处理，运营看板后置 |

## 9. 交付检查清单

- [ ] 目录结构与详细文件树一致。
- [ ] SQL 可初始化所有表和演示数据。
- [ ] 后端服务按端口独立启动。
- [ ] 前端只通过 API Gateway 访问后端。
- [ ] JWT 与管理员权限生效。
- [ ] 商品浏览/搜索/详情/发布/编辑/下架/已售流程可用。
- [ ] 图片上传保存到本地磁盘并返回可访问 URL。
- [ ] 收藏、个人中心和私信流程可用。
- [ ] DeepSeek 生成/审核可用，异常时能降级到人工审核。
- [ ] 举报和管理员审核流程可用。
- [ ] 前端覆盖游客、普通用户、卖家、管理员角色。
- [ ] Nginx、本地启动脚本和 README 完成并验证。
- [ ] 最终演示脚本可以从干净启动完整跑通。

## 10. 已拆分的阶段计划书

1. `2026-06-30-phase-0-foundation-database-plan.md`：基础设施、项目骨架与数据库。
2. `2026-06-30-phase-1-auth-user-plan.md`：网关、认证与用户。
3. `2026-06-30-phase-2-file-product-mvp-plan.md`：文件与商品 MVP。
4. `2026-06-30-phase-3-favorite-profile-message-plan.md`：收藏、个人中心与私信。
5. `2026-06-30-phase-4-ai-integration-plan.md`：DeepSeek AI 集成。
6. `2026-06-30-phase-5-report-admin-plan.md`：举报与管理后台。
7. `2026-06-30-phase-6-integration-deployment-plan.md`：联调、部署与答辩准备。
