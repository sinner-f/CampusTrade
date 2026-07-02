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

`scripts/init-database.sql` can also be run as a single reset script in a local demo environment. It drops and recreates `campus_secondhand`.

## Local Startup

1. Start local MySQL 8 and create the database with the SQL scripts above.
2. Start the gateway or a single backend service:

```powershell
cd backend
mvn -pl common-core test
mvn -pl user-service spring-boot:run -Dspring-boot.run.profiles=dev
```

3. Start the frontend:

```powershell
cd frontend
pnpm install
pnpm dev
```

4. Open `http://localhost:5173`.

## Environment Variables

| Name | Default | Purpose |
| --- | --- | --- |
| `VITE_API_BASE_URL` | `http://localhost:8080/api/v1` | Frontend API base URL |
| `MYSQL_HOST` | `localhost` | Backend datasource host |
| `MYSQL_PORT` | `3306` | Backend datasource port |
| `MYSQL_DATABASE` | `campus_secondhand` | Backend datasource schema |
| `MYSQL_USERNAME` | `root` | Backend datasource username |
| `MYSQL_PASSWORD` | empty | Backend datasource password |
| `JWT_SECRET` | required | JWT signing secret for auth-service and api-gateway |
| `INTERNAL_TOKEN` | required | Internal service token used only between gateway/services |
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

When `AI_ENABLED=false`, generation returns a friendly failure and content audit returns `ERROR`, which product-service maps to `PENDING_REVIEW` so product publishing can continue into manual review.

## Demo Accounts

Seed data creates placeholder accounts for local demos. Password hashes are BCrypt-compatible examples and should be replaced before any non-demo use.

| Role | Login |
| --- | --- |
| Admin | `admin@example.com` |
| Seller | `seller@example.com` |
| Buyer | `buyer@example.com` |

## Troubleshooting

- If PowerShell blocks `openspec.ps1`, use `openspec.cmd`.
- If service startup fails because MySQL is unavailable, confirm `MYSQL_*` values or start only modules that do not need a datasource yet.
- Real uploaded files are ignored by git; only `.gitkeep` placeholders are tracked in `uploads/`.
