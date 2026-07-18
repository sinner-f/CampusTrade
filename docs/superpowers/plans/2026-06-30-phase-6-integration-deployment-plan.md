# 阶段 6：联调、部署与答辩准备 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` (recommended) or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将前端、Gateway、多后端服务、MySQL、uploads、Nginx 和演示数据收敛成可稳定复现的本地演示系统。

**Architecture:** 开发模式使用 Vite + 多 Spring Boot 服务；演示模式使用 Nginx 托管前端 `dist`，代理 `/api` 到 Gateway `8080`，映射 `/uploads` 到本地上传目录。脚本负责初始化数据库、启动/停止服务、执行烟测和生成答辩演示步骤。

**Tech Stack:** Nginx、Spring Boot JAR、Maven、pnpm、MySQL、PowerShell/Bash、可选 Docker Compose、curl 或 HTTPie。

---

## Files

- Create: `scripts/start-all.bat`
- Create: `scripts/start-all.sh`
- Create: `scripts/stop-all.bat`
- Create: `scripts/stop-all.sh`
- Create: `scripts/init-database.sql`
- Create: `scripts/smoke-test.ps1`
- Create: `scripts/smoke-test.sh`
- Create: `docker-compose.yml`
- Create: `nginx/campus-trade.conf`
- Modify: `README.md`
- Modify: `docs/部署说明.md`
- Create: `docs/演示脚本.md`
- Create: `docs/接口烟测清单.md`
- Modify: `frontend/.env.production`
- Modify: service `application-prod.yml` files where needed

## Tasks

### Task 1: Local Environment Configuration

**Purpose:** 明确开发和演示环境差异，避免“我这里能跑”的隐性配置。

**Implementation detail:**
- [ ] Add `.env.example` for frontend and backend environment variables.
- [ ] Document required variables: MySQL host/user/password/db, upload root, internal token, JWT secret, DeepSeek API key, AI fake mode.
- [ ] Add `application-prod.yml` for Gateway and each service with production-like local settings.
- [ ] Ensure secrets are not committed. Use placeholders in examples.
- [ ] Add README section for Windows PowerShell and Linux/macOS shell differences.
- [ ] Add port conflict troubleshooting commands.

### Task 2: Database Initialization Script

**Purpose:** 一条命令初始化数据库和演示数据。

**Implementation detail:**
- [ ] `scripts/init-database.sql` should source or contain `01_create_database`, `02_create_tables`, `03_insert_mock_data`, `04_update_indexes`.
- [ ] Add README command for MySQL CLI:

```powershell
mysql -uroot -p < scripts/init-database.sql
```

- [ ] Add idempotency notes: whether script drops/recreates database or only creates missing objects.
- [ ] For demo reset, provide an explicit destructive reset command in docs, not hidden in normal startup.
- [ ] Verify seed users, products, messages, reports, and admin logs exist.

### Task 3: Start and Stop Scripts

**Purpose:** 降低多服务启动成本，保证答辩前可以快速恢复系统。

**Implementation detail:**
- [ ] `start-all.bat` starts backend services in dependency-aware order: gateway can start first or last, but database must be ready first.
- [ ] Start order recommendation: MySQL/Redis, user-service, auth-service, file-service, ai-service, product-service, favorite-service, message-service, report-service, admin-service, api-gateway.
- [ ] Write logs to `logs/<service>.log`.
- [ ] Store process IDs in a local runtime file such as `logs/pids.txt`.
- [ ] `stop-all.bat` stops recorded PIDs.
- [ ] Add `.sh` equivalents for Linux/macOS.
- [ ] Scripts should fail with clear messages if Maven, Java, pnpm, or MySQL are missing.
- [ ] Do not hard-code developer-specific absolute paths.

### Task 4: Optional Docker Compose

**Purpose:** 只把 MySQL/Redis 容器化，后端服务仍保持普通本地 JAR 运行，符合课程项目简单部署目标。

**Implementation detail:**
- [ ] Create `docker-compose.yml` with MySQL and optional Redis.
- [ ] Map MySQL `3306:3306` and Redis `6379:6379`.
- [ ] Configure MySQL database, user, password through `.env` variables or documented defaults.
- [ ] Persist MySQL data in a named volume.
- [ ] Do not put backend services into compose unless explicitly requested.
- [ ] Add README commands:

```powershell
docker compose up -d mysql redis
docker compose down
```

### Task 5: Nginx Demo Configuration

**Purpose:** 演示阶段用单入口访问前端、API 和上传图片。

**Implementation detail:**
- [ ] Create `nginx/campus-trade.conf`.
- [ ] Serve frontend build output from `frontend/dist`.
- [ ] Proxy `/api/` to `http://127.0.0.1:8080/api/`.
- [ ] Map `/uploads/` to local upload directory with `alias`.
- [ ] Add upload body size limit at least 5MB plus overhead, for example `client_max_body_size 8m`.
- [ ] Add cache headers for uploaded images if safe.
- [ ] Document Windows path variant and Linux/macOS path variant.
- [ ] Test static frontend refresh routes; configure fallback to `index.html`.

### Task 6: Frontend Production Build

**Purpose:** 验证 Vite 构建产物能被 Nginx 托管。

**Implementation detail:**
- [ ] Set `frontend/.env.production` API base to `/api/v1`.
- [ ] Run:

```powershell
cd frontend
pnpm build
```

Expected: `frontend/dist` is generated without TypeScript or build errors.

- [ ] Serve `dist` through Nginx and verify page refresh on nested routes works.
- [ ] Verify uploaded images render through `/uploads/**`.

### Task 7: API Smoke Test Script

**Purpose:** 用脚本快速证明后端主链路可用。

**Smoke path:**
1. Register or login normal user.
2. Get current user.
3. List categories.
4. List products.
5. Upload image or reuse seeded image URL.
6. Publish product.
7. Get product detail.
8. Favorite product.
9. Create conversation.
10. Send message.
11. Submit report.
12. Login admin.
13. List admin products.
14. Approve/reject/off-shelf product.
15. Handle report.

**Implementation detail:**
- [ ] Implement `scripts/smoke-test.ps1` for Windows.
- [ ] Implement `scripts/smoke-test.sh` for Linux/macOS.
- [ ] Scripts should print step name, HTTP status, and key response fields.
- [ ] Fail fast on non-200 business code unless the step intentionally expects failure.
- [ ] Do not require external DeepSeek availability; set AI fake mode for smoke tests.
- [ ] Save sample output to `docs/接口烟测清单.md` or document expected output.

### Task 8: Browser Demo Script

**Purpose:** 答辩时按固定路径演示，减少临场找按钮和造数据。

**Implementation detail:**
- [ ] Create `docs/演示脚本.md`.
- [ ] Include roles and accounts: admin, seller, buyer.
- [ ] Include route-by-route demo:
  - Visitor browses product list and detail.
  - Buyer registers/logins.
  - Seller publishes product with image.
  - Seller uses AI generation.
  - Buyer favorites product.
  - Buyer contacts seller.
  - Seller replies.
  - Buyer reports product or message.
  - Admin reviews pending product/report and changes status.
- [ ] Include fallback demo path if DeepSeek is unavailable.
- [ ] Include reset instructions to restore database and uploads.

### Task 9: Final Hardening Checklist

**Purpose:** 在提交前扫掉会破坏演示的常见问题。

**Implementation detail:**
- [ ] Run backend tests for all modules:

```powershell
cd backend
mvn test
```

- [ ] Run frontend checks:

```powershell
cd frontend
pnpm build
```

- [ ] Run smoke test script against local Gateway.
- [ ] Test with a fresh browser profile or incognito window.
- [ ] Confirm no secrets in Git:

```powershell
git diff --cached
rg -n "DEEPSEEK_API_KEY|jwt.secret|password:" .
```

- [ ] Confirm README startup instructions match actual commands.
- [ ] Confirm all planned P0/P1 demo features have screenshots or written proof in docs if needed.

## Verification

- [ ] `scripts/init-database.sql` initializes a clean database.
- [ ] `start-all` starts all backend services and writes logs.
- [ ] `stop-all` stops all recorded services.
- [ ] `pnpm build` succeeds.
- [ ] Nginx serves frontend and uploaded images.
- [ ] `/api/v1/**` works through Nginx to Gateway.
- [ ] Smoke test completes full user/admin flow.
- [ ] `docs/演示脚本.md` can be followed without improvising data.

## Commit

```powershell
git add scripts docker-compose.yml nginx README.md docs frontend backend
git commit -m "chore: add integration deployment and demo readiness"
```

