# 阶段 0：基础设施、项目骨架与数据库 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` (recommended) or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 搭建完整项目骨架、公共契约、基础网关、前端壳和 MySQL 初始化脚本，让后续阶段可以在稳定结构上并行开发。

**Architecture:** 根目录按详细文件树拆为 `frontend/`、`backend/`、`sql/`、`scripts/`、`uploads/`、`docs/`、`nginx/`。后端使用 Maven 父工程管理多 Spring Boot 服务，公共对象集中在 `backend/common-core`，服务之间后续只通过 HTTP API 调用。数据库脚本先建立所有业务表和演示数据，便于各服务独立落地。

**Tech Stack:** Java 17、Spring Boot、Maven、MyBatis-Plus、MySQL、React、Vite、TypeScript、Axios、PowerShell/Bash scripts。

---

## Files

- Create: `README.md`
- Create: `.gitignore`
- Create: `frontend/package.json`
- Create: `frontend/index.html`
- Create: `frontend/vite.config.ts`
- Create: `frontend/tsconfig.json`
- Create: `frontend/.env.development`
- Create: `frontend/src/main.tsx`
- Create: `frontend/src/App.tsx`
- Create: `frontend/src/router/index.tsx`
- Create: `frontend/src/api/request.ts`
- Create: `frontend/src/utils/token.ts`
- Create: `frontend/src/styles/global.css`
- Create: `backend/pom.xml`
- Create: `backend/common-core/pom.xml`
- Create: `backend/common-core/src/main/java/com/campus/common/result/Result.java`
- Create: `backend/common-core/src/main/java/com/campus/common/result/ResultCode.java`
- Create: `backend/common-core/src/main/java/com/campus/common/exception/BusinessException.java`
- Create: `backend/common-core/src/main/java/com/campus/common/constant/SecurityConstants.java`
- Create: `backend/api-gateway/pom.xml`
- Create: `backend/api-gateway/src/main/java/com/campus/gateway/GatewayApplication.java`
- Create: `backend/api-gateway/src/main/resources/application-dev.yml`
- Create: service skeletons for `auth-service`, `user-service`, `product-service`, `file-service`, `ai-service`, `message-service`, `favorite-service`, `report-service`, `admin-service`
- Create: `sql/01_create_database.sql`
- Create: `sql/02_create_tables.sql`
- Create: `sql/03_insert_mock_data.sql`
- Create: `sql/04_update_indexes.sql`
- Create: `uploads/temp/.gitkeep`
- Create: `scripts/init-database.sql`

## Tasks

### Task 1: Root Structure and Repository Basics

**Purpose:** 先把仓库结构固定下来，避免后续服务、脚本和前端文件散落在临时目录里。

**Implementation detail:**
- [ ] Create root directories listed in the target file tree.
- [ ] Add `.gitignore` entries for `node_modules/`, `target/`, `.env.local`, `.env.production.local`, logs, temporary upload files, and IDE metadata.
- [ ] Add `README.md` with local port map: frontend `5173`, gateway `8080`, services `8101-8109`, MySQL `3306`, optional Redis `6379`.
- [ ] In `README.md`, add sections: project overview, architecture constraints, service port table, local startup order, environment variables, and troubleshooting.
- [ ] Add placeholder documentation files under `docs/`: `需求文档.md`, `架构设计.md`, `接口文档.md`, `数据库设计.md`, `部署说明.md`. Each file should point readers back to the final source `.docx` until the docs are converted.
- [ ] Create upload directories: `uploads/products/2026/06`, `uploads/avatars`, `uploads/temp`.
- [ ] Add `uploads/temp/.gitkeep`, and keep real uploaded images ignored except curated demo assets.
- [ ] Verify directory structure with:

```powershell
Get-ChildItem -Name
```

Expected: shows `backend`, `frontend`, `sql`, `scripts`, `uploads`, `docs`, `nginx`.

### Task 2: Backend Maven Parent and Common Core

**Purpose:** 统一依赖版本和 API 返回格式，避免每个服务重复定义响应、错误码、异常和安全常量。

**Implementation detail:**
- [ ] Create `backend/pom.xml` with modules for all backend services and `common-core`.
- [ ] Add dependency management for Spring Boot, Spring Web, Spring Security, MyBatis-Plus, MySQL Driver, Lombok, validation, and test dependencies.
- [ ] Implement `Result<T>` with fields `code`, `message`, `data` and factory methods `success(data)` and `fail(code, message)`.
- [ ] Implement `ResultCode` with `SUCCESS=200`, `BAD_REQUEST=400`, `UNAUTHORIZED=401`, `FORBIDDEN=403`, `NOT_FOUND=404`, `CONFLICT=409`, `SYSTEM_ERROR=500`, `EXTERNAL_SERVICE_ERROR=502`.
- [ ] Implement `BusinessException` carrying an integer code and message.
- [ ] Implement `SecurityConstants` with `AUTHORIZATION_HEADER`, `BEARER_PREFIX`, `INTERNAL_TOKEN_HEADER`.
- [ ] Add `PageResult<T>` with fields `records`, `page`, `size`, `total`, `pages`, matching the interface document.
- [ ] Add `UserRole`, `UserStatus`, `ProductStatus`, `AuditResult`, `RiskLevel`, `TargetType` constants or enums in common-core only if they are shared as DTO/API values; do not put business services in common-core.
- [ ] Add `GlobalExceptionHandler` pattern to common-core if reused through component scan; otherwise document that each service imports or copies the handler intentionally.
- [ ] Add unit tests for `Result.success`, `Result.fail`, `PageResult`, and `BusinessException`.
- [ ] Run:

```powershell
cd backend
mvn -pl common-core test
```

Expected: build succeeds.

### Task 3: Backend Service Skeletons

**Purpose:** 让所有后端服务具备一致启动方式、配置方式和健康检查方式。

**Implementation detail:**
- [ ] For each service, create `pom.xml`, `Application.java`, and `src/main/resources/application-dev.yml`.
- [ ] Assign ports: `auth-service 8101`, `user-service 8102`, `product-service 8103`, `file-service 8104`, `ai-service 8105`, `message-service 8106`, `favorite-service 8107`, `report-service 8108`, `admin-service 8109`.
- [ ] Add a temporary health endpoint in each service returning `Result.success("ok")` at `/internal/health`.
- [ ] Every service `pom.xml` depends on `common-core`.
- [ ] Services that will use MyBatis-Plus include mapper scanning and database configuration placeholders.
- [ ] Add per-service `spring.application.name`, `server.port`, datasource placeholder, logging level, and internal token config.
- [ ] Use consistent package names:
  - `com.campus.auth`
  - `com.campus.user`
  - `com.campus.product`
  - `com.campus.file`
  - `com.campus.ai`
  - `com.campus.message`
  - `com.campus.favorite`
  - `com.campus.report`
  - `com.campus.admin`
  - `com.campus.gateway`
- [ ] Add a short `backend/README.md` explaining how to run one service and how service ports map to modules.
- [ ] Run one service at a time:

```powershell
cd backend
mvn -pl user-service spring-boot:run -Dspring-boot.run.profiles=dev
```

Expected: user-service starts on port `8102`.

### Task 4: API Gateway Base

**Purpose:** 固定前端唯一入口和路由前缀，后续阶段只需要补鉴权和具体服务转发。

**Implementation detail:**
- [ ] Create `GatewayApplication`.
- [ ] Add CORS config allowing frontend dev origin `http://localhost:5173`.
- [ ] Add gateway route placeholders for `/api/v1/auth/**`, `/api/v1/users/**`, `/api/v1/products/**`, `/api/v1/files/**`, `/api/v1/ai/**`, `/api/v1/conversations/**`, `/api/v1/favorites/**`, `/api/v1/reports/**`, `/api/v1/admin/**`.
- [ ] Add `/actuator/health` or `/internal/health` availability check.
- [ ] Add request logging with method, path, status, elapsed milliseconds, and request ID.
- [ ] Add gateway config keys for all downstream base URLs so local ports can change without code edits.
- [ ] Add a public route allowlist placeholder for auth and visitor product browsing.
- [ ] Do not implement full JWT behavior here; that belongs to Phase 1. Keep the filter disabled or pass-through until auth exists.
- [ ] Run:

```powershell
cd backend
mvn -pl api-gateway spring-boot:run -Dspring-boot.run.profiles=dev
```

Expected: gateway starts on `8080`.

### Task 5: Frontend Shell

**Purpose:** 提供后续页面开发的路由、请求、样式和登录态承载点。

**Implementation detail:**
- [ ] Create Vite React TypeScript app in `frontend/`.
- [ ] Add route shell for `/`, `/login`, `/register`, `/products/:id`, `/publish`, `/messages`, `/profile`, `/admin`.
- [ ] Implement `frontend/src/api/request.ts` with Axios base URL from `VITE_API_BASE_URL`.
- [ ] Implement `frontend/src/utils/token.ts` with `getToken`, `setToken`, `clearToken`.
- [ ] Add global CSS and a minimal layout with navigation placeholders.
- [ ] Add `frontend/src/types/common.ts` with `ApiResponse<T>` and `PageResult<T>`.
- [ ] Add request interceptor for JWT and response interceptor for unified `{ code, message, data }`.
- [ ] Add a single `Loading` and `Empty` component in `frontend/src/components/common/` for immediate reuse.
- [ ] Keep visual style quiet and utilitarian: compact navigation, clear content width, no marketing landing page.
- [ ] Use placeholder pages that show route names only until real phase pages are implemented.
- [ ] Run:

```powershell
cd frontend
pnpm install
pnpm dev
```

Expected: Vite starts on `5173` and renders the app shell.

### Task 6: Database Schema Scripts

**Purpose:** 数据库先行，让后端服务和联调数据都有稳定基础。

**Implementation detail:**
- [ ] Create database `campus_trade`.
- [ ] Create all required tables in `02_create_tables.sql`: `user_account`, `auth_token_blacklist`, `auth_verification_code`, `product_category`, `product`, `product_image`, `product_audit_log`, `file_record`, `ai_generate_log`, `ai_audit_log`, `conversation`, `message_record`, `favorite`, `report`, `admin_operation_log`.
- [ ] Use `utf8mb4` and explicit indexes from the database document.
- [ ] Ensure unique keys for account uniqueness, favorites, and conversation round uniqueness.
- [ ] Add comments for every table and important column because this project will be read in course review.
- [ ] Use `BIGINT UNSIGNED` primary keys with auto increment.
- [ ] Use `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` and `updated_at ... ON UPDATE CURRENT_TIMESTAMP` where needed.
- [ ] Store money as `DECIMAL(10,2)`, not floating point.
- [ ] Store status fields as `VARCHAR` enum strings matching the interface document.
- [ ] Keep foreign keys optional unless the team explicitly wants strict FK constraints; document the choice in `数据库设计.md`.
- [ ] Add product search indexes: category/status/created time, seller/status, price, keyword-assisted title index where appropriate.
- [ ] Add message indexes: conversation/created time, receiver/read status.
- [ ] Run:

```powershell
mysql -uroot -p < sql/01_create_database.sql
mysql -uroot -p campus_trade < sql/02_create_tables.sql
```

Expected: all tables are created without SQL errors.

### Task 7: Seed Data and Index Script

**Purpose:** 一键获得可演示数据，后续页面不需要手工造数据。

**Implementation detail:**
- [ ] Insert categories `DIGITAL`, `BOOK`, `DAILY`, `CLOTHING`, `SPORT`, `BEAUTY`, `OTHER`.
- [ ] Insert one admin user and at least three normal users with BCrypt-compatible password hashes.
- [ ] Insert demo products, product images, favorites, conversations, messages, reports, and upload records.
- [ ] Add `04_update_indexes.sql` for search and list indexes used by product, message, favorite, report, and admin queries.
- [ ] Demo products should include multiple statuses: `ON_SALE`, `SOLD`, `OFF_SHELF`, `PENDING_REVIEW`, `REJECTED`.
- [ ] Demo messages should include read and unread examples for both buyer and seller.
- [ ] Demo reports should include `PENDING`, `RESOLVED`, and `REJECTED`.
- [ ] Demo admin operation logs should include at least one product audit and one user status change.
- [ ] Put the seed login accounts in README, for example admin and two normal users, but never include real secrets.
- [ ] If demo images are not available yet, use small placeholder files and mark them as demo assets in README.
- [ ] Run:

```powershell
mysql -uroot -p campus_trade < sql/03_insert_mock_data.sql
mysql -uroot -p campus_trade < sql/04_update_indexes.sql
```

Expected: demo data exists and repeated index script execution is safe or clearly documented.

## Verification

- [ ] `mvn -pl common-core test` passes.
- [ ] Each backend service starts with profile `dev`.
- [ ] `pnpm dev` starts frontend on `5173`.
- [ ] MySQL scripts create and seed the database from an empty state.
- [ ] `uploads/temp/.gitkeep` exists and upload directories are ready.
- [ ] Scan README, backend, frontend, SQL, and docs for unfinished planning markers; only generated IDE comments may remain.
- [ ] Root README tells a new developer how to start the project in under 10 minutes.

## Commit

```powershell
git add README.md .gitignore frontend backend sql scripts uploads docs
git commit -m "chore: scaffold platform foundation and database"
```
