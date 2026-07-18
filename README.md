# Campus Secondhand Platform

校园二手交易平台是一个本地部署的前后端分离课程项目。后端按服务拆分，前端只访问 API Gateway，业务服务之间后续只通过 HTTP API 调用，不直接调用 Java 方法或跨服务读表。

## Tech Stack

- Frontend: React, Vite, TypeScript, React Router, Axios
- Backend: Java 17, Spring Boot 3, Maven, Spring Cloud Gateway, MyBatis-Plus
- Database: MySQL 8, optional Redis
- Storage: local `uploads/` directory
- AI: DeepSeek API with local fake mode for demos

## Ports

| Service | Port |
| --- | ---: |
| frontend | 5173 |
| api-gateway | 8080 |
| auth-service | 8101 |
| user-service | 8102 |
| product-service | 8103 |
| file-service | 8104 |
| ai-service | 8105 |
| message-service | 8106 |
| favorite-service | 8107 |
| report-service | 8108 |
| admin-service | 8109 |
| MySQL | 3306 |
| Redis, optional | 6379 |

## Database

The final database document names the local schema `campus_secondhand`; the phase plan contains an older sample command using `campus_trade`. This implementation uses `campus_secondhand`.

```powershell
mysql -uroot -p < sql/01_create_database.sql
mysql -uroot -p campus_secondhand < sql/02_create_tables.sql
mysql -uroot -p campus_secondhand < sql/03_insert_mock_data.sql
mysql -uroot -p campus_secondhand < sql/04_update_indexes.sql
```

`scripts/init-database.sql` can also be run as a single non-destructive local initialization script:

```powershell
mysql -uroot -p < scripts/init-database.sql
```

For a local demo reset only, use the explicit dangerous script:

```powershell
mysql -uroot -p < scripts/reset-demo-database.sql
```

## Local Startup

1. Copy the environment template:

```powershell
copy .env.example .env
```

2. Initialize the local database:

```powershell
mysql -uroot -proot < scripts/init-database.sql
```

3. Start all local services:

```powershell
scripts\start-all.bat
```

```bash
sh scripts/start-all.sh
```

Logs are written to `logs/<service>.log`; PIDs are written to `logs/pids.txt`.

4. Stop all services started by the script:

```powershell
scripts\stop-all.bat
```

```bash
sh scripts/stop-all.sh
```

5. Open `http://localhost:5173`.

## Nginx Demo

Build the frontend:

```powershell
cd frontend
pnpm install
pnpm build
```

Use `nginx/campus-trade.conf` as the Nginx site config. It serves `frontend/dist`, proxies `/api/` to `http://127.0.0.1:8080/api/`, serves `/uploads/`, and falls back SPA refreshes to `index.html`.

## Smoke Test

Windows:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/smoke-test.ps1
```

Linux/macOS:

```bash
sh scripts/smoke-test.sh
```

Each step prints the step name, HTTP status, business code, and a key id. See `docs/接口烟测清单.md`.

## Environment Variables

| Name | Default | Purpose |
| --- | --- | --- |
| `VITE_API_BASE_URL` | `http://localhost:8080/api/v1` | Frontend API base URL |
| `MYSQL_HOST` | `localhost` | Backend datasource host |
| `MYSQL_PORT` | `3306` | Backend datasource port |
| `MYSQL_DATABASE` | `campus_secondhand` | Backend datasource schema |
| `MYSQL_USER` / `MYSQL_USERNAME` | `root` | Backend datasource username |
| `MYSQL_PASSWORD` | `root` | Backend datasource password for the local Docker MySQL profile |
| `JWT_SECRET` | demo-safe placeholder | JWT signing secret for auth-service and api-gateway; must be at least 32 characters |
| `INTERNAL_TOKEN` | demo-safe placeholder | Internal service token used only between gateway/services; must be at least 32 characters |
| `UPLOAD_ROOT` | `uploads` | Local upload root |
| `AI_ENABLED` | `true` | Enable ai-service generation and audit logic |
| `AI_FAKE_MODE` | `true` | Return stable fake AI data without calling DeepSeek |
| `DEEPSEEK_API_KEY` | empty | DeepSeek API key, read only by ai-service from the environment |
| `DEEPSEEK_BASE_URL` | `https://api.deepseek.com` | DeepSeek API base URL |
| `DEEPSEEK_MODEL` | `deepseek-chat` | DeepSeek chat model name |
| `AI_TIMEOUT_SECONDS` | `10` | ai-service external HTTP timeout |
| `AI_SERVICE_BASE_URL` | `http://localhost:8105` | product-service internal ai-service URL |

## DeepSeek AI

`ai-service` exposes `POST /api/v1/ai/generate-description`, `POST /api/v1/ai/audit-content`, and internal `POST /internal/v1/ai/audit-content`.

For local demos, keep `AI_FAKE_MODE=true`; this avoids external API calls and returns deterministic drafts/audit results. To use DeepSeek, set `AI_FAKE_MODE=false` and provide `DEEPSEEK_API_KEY` as an environment variable. Do not commit API keys, and do not expose them through frontend `.env` files.

Enable real DeepSeek locally:

```powershell
copy .env.example .env
# Edit .env:
# DEEPSEEK_API_KEY=<your DeepSeek API key>
# AI_FAKE_MODE=false
# AI_ENABLED=true
scripts\stop-all.bat
scripts\start-all.bat
```

Only `ai-service` reads `DEEPSEEK_API_KEY`. The frontend should keep using `VITE_API_BASE_URL` and must never receive the key. If DeepSeek is unavailable, generation returns a friendly error and product audit falls back to manual review.

When `AI_ENABLED=false`, generation returns a friendly failure and content audit returns `ERROR`, which product-service maps to `PENDING_REVIEW` so product publishing can continue into manual review.

## Demo Accounts

Seed data creates placeholder accounts for local demos. Password hashes are BCrypt-compatible examples and should be replaced before any non-demo use.

| Role | Login |
| --- | --- |
| Admin | `admin@example.com` |
| Seller | `seller@example.com` |
| Buyer | `buyer@example.com` |

Default demo password: `password123`.

## Deployment Docs

- `docs/部署说明.md`
- `docs/演示脚本.md`
- `docs/接口烟测清单.md`
- `nginx/campus-trade.conf`

## Troubleshooting

- If PowerShell blocks `openspec.ps1`, use `openspec.cmd`.
- If PowerShell blocks local scripts, run them with `-ExecutionPolicy Bypass`.
- If pnpm reports ignored build scripts for `esbuild`, run `pnpm approve-builds` in `frontend` and approve `esbuild`, or use the already installed local binaries for verification.
- If a port is busy, use `netstat -ano | findstr :8080` on Windows or `lsof -i :8080` on Linux/macOS.
- If service startup fails because MySQL is unavailable, confirm `MYSQL_*` values or start only modules that do not need a datasource yet.
- If AI calls are unstable, keep `AI_FAKE_MODE=true`.
- Real uploaded files are ignored by git; only `.gitkeep` placeholders are tracked in `uploads/`.
