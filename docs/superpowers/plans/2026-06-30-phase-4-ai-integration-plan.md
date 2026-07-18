# 阶段 4：DeepSeek AI 集成 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` (recommended) or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 接入 DeepSeek API，为商品发布提供标题/描述草稿生成和文本内容审核，同时保证 AI 异常时主流程可降级到人工审核。

**Architecture:** ai-service 是唯一持有 DeepSeek API Key、构造 Prompt、调用外部 API、记录 AI 日志的服务。product-service 在发布/编辑时通过 HTTP 调 ai-service 审核内容，并根据状态机更新商品状态。前端只调用 Gateway 的 `/api/v1/ai/**` 生成草稿，不接触 API Key。

**Tech Stack:** Spring Boot、WebClient 或 RestTemplate、DeepSeek Chat API、MyBatis-Plus、MySQL、React、Axios、TypeScript。

---

## Files

- Create: `backend/ai-service/src/main/java/com/campus/ai/controller/AiController.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/service/AiGenerateService.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/service/AiAuditService.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/service/impl/DeepSeekGenerateServiceImpl.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/service/impl/DeepSeekAuditServiceImpl.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/client/DeepSeekClient.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/config/DeepSeekProperties.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/prompt/ProductDescriptionPrompt.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/prompt/ContentAuditPrompt.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/entity/AiGenerateLog.java`
- Create: `backend/ai-service/src/main/java/com/campus/ai/entity/AiAuditLog.java`
- Modify: `backend/product-service/src/main/java/com/campus/product/client/AiClient.java`
- Modify: `backend/product-service/src/main/java/com/campus/product/service/impl/ProductServiceImpl.java`
- Create: `frontend/src/api/aiApi.ts`
- Modify: `frontend/src/components/product/ProductForm.tsx`
- Modify: `frontend/src/pages/ProductPublish/index.tsx`
- Modify: `frontend/src/pages/ProductEdit/index.tsx`

## Tasks

### Task 1: AI Service Configuration

**Purpose:** 安全地配置 DeepSeek API，不把密钥提交到 Git。

**Implementation detail:**
- [ ] Add `DeepSeekProperties` with fields `baseUrl`, `apiKey`, `model`, `timeoutMs`, `enabled`.
- [ ] Read API Key from environment variable such as `DEEPSEEK_API_KEY`.
- [ ] Add `.env` or local config examples with placeholder values only.
- [ ] Add startup validation: if `enabled=true` and API Key missing, service starts with clear warning or fails fast based on chosen policy. For course demo, prefer warning plus fallback disabled mode.
- [ ] Configure HTTP timeout and max response size.
- [ ] Add a local fake AI mode for tests and offline demo.
- [ ] Ensure logs never print API Key or full sensitive prompts.

### Task 2: Description Generation API

**Endpoint contract:**

```http
POST /api/v1/ai/generate-description
Authorization: Bearer <token>
```

Request:

```json
{
  "keywords": "iPhone 13 九成新 128G 蓝色",
  "categoryCode": "DIGITAL",
  "condition": "LIKE_NEW",
  "price": 2500
}
```

Response data:

```json
{
  "title": "九成新 iPhone 13 128G 蓝色",
  "description": "出一台九成新的 iPhone 13..."
}
```

**Implementation detail:**
- [ ] Implement request validation: keywords 2-200 chars, categoryCode required, price optional but positive if provided.
- [ ] Build prompt that asks for concise campus secondhand title and honest description.
- [ ] Instruct model not to invent unsupported facts such as warranty, invoice, repair history, or accessories unless user provided them.
- [ ] Parse model response into title and description. Prefer JSON response format in prompt.
- [ ] If parsing fails, use fallback extraction or return `502` with useful message.
- [ ] Insert `ai_generate_log` with user ID, request summary, generated title/description, model name, success flag, error message.
- [ ] Add tests for normal generation, disabled fake mode, malformed model response, and timeout.

### Task 3: Content Audit API

**Endpoint contract:**

```http
POST /api/v1/ai/audit-content
Authorization: Bearer <token>
```

Request:

```json
{
  "title": "九成新 iPhone 13",
  "content": "出售九成新 iPhone 13，无维修记录"
}
```

Response data:

```json
{
  "passed": false,
  "result": "MANUAL_REVIEW",
  "riskLevel": "MEDIUM",
  "reason": "内容需要人工确认",
  "suggestion": "请管理员复核商品描述"
}
```

**Implementation detail:**
- [ ] Implement audit prompt with allowed result values `PASS`, `REJECT`, `MANUAL_REVIEW`, `ERROR`.
- [ ] Ask model to classify risk as `LOW`, `MEDIUM`, `HIGH`, or `UNKNOWN`.
- [ ] Add local sensitive-word precheck for clearly risky words before or after model call.
- [ ] Map clean content to `PASS`, uncertain content to `MANUAL_REVIEW`, explicit illegal/prohibited content to `REJECT`.
- [ ] Insert `ai_audit_log` with target type, target ID if available, content summary, result, risk level, reason, success flag.
- [ ] Never store API Key or raw huge payloads in logs.
- [ ] Add tests for pass, manual review, reject, model timeout, and malformed output.

### Task 4: Internal AI APIs

**Purpose:** product-service 应通过内部接口审核商品发布，不直接调用 DeepSeek。

**Implementation detail:**
- [ ] Add `/internal/v1/ai/audit-content` requiring `X-Internal-Token`.
- [ ] Add `/internal/v1/ai/generate-description` only if product-service needs it later; frontend public generate can go through Gateway.
- [ ] Include caller user ID in internal request when available.
- [ ] Ensure internal and public endpoints share service logic, not duplicate prompt code.
- [ ] Add test: missing internal token returns `403`.

### Task 5: Product Publish/Edit Audit Integration

**Purpose:** 商品状态必须遵循接口文档中的 AI 审核状态机。

**Implementation detail:**
- [ ] Implement `AiClient` in product-service for internal audit call.
- [ ] On product create, call ai-service with title and description before final status assignment.
- [ ] On product edit, re-run audit and update status accordingly.
- [ ] Map results:
  - `PASS` -> product status `ON_SALE`
  - `MANUAL_REVIEW` -> product status `PENDING_REVIEW`
  - `REJECT` -> product status `REJECTED`
  - `ERROR` or ai-service unavailable -> product status `PENDING_REVIEW`
- [ ] Save `product_audit_log` with AI result, risk level, reason, and request timestamp.
- [ ] Return create/update response with `productId`, `status`, `auditResult`, `auditReason`.
- [ ] Ensure AI failure does not roll back product creation unless database write fails.
- [ ] Add tests for each audit result mapping.

### Task 6: Frontend AI Generate UX

**Purpose:** 降低用户发帖成本，但用户必须能编辑 AI 生成内容。

**Implementation detail:**
- [ ] Implement `aiApi.generateDescription`.
- [ ] Add “AI 生成标题/描述” action to `ProductForm`.
- [ ] Use current keywords/title hints, category, condition, and price as input.
- [ ] Show loading state while generating.
- [ ] Put returned title/description into editable fields, not read-only preview.
- [ ] If AI generation fails, show friendly error and keep existing form content.
- [ ] Disable generate button when required context is missing.
- [ ] Do not auto-submit after generation.

### Task 7: Observability and Fallback

**Purpose:** AI 服务不可控，必须能排查和降级。

**Implementation detail:**
- [ ] Add structured logs for request ID, user ID, AI type, success/failure, elapsed time.
- [ ] Add config `ai.fake-mode=true` for offline demo returning deterministic title/description and audit results.
- [ ] Add admin-readable audit reasons in product responses for pending/rejected products.
- [ ] Add README section: how to set DeepSeek API Key, how to enable fake mode, how to troubleshoot `502`.

## Verification

- [ ] With fake mode enabled, frontend can generate title/description.
- [ ] With fake mode enabled, product publish maps PASS to `ON_SALE`.
- [ ] Simulated risky content maps to `PENDING_REVIEW` or `REJECTED`.
- [ ] Simulated AI timeout maps to `PENDING_REVIEW`, not failed publish.
- [ ] `ai_generate_log` and `ai_audit_log` contain records after calls.
- [ ] API Key is not present in Git status, logs, or committed config.

## Commit

```powershell
git add backend/ai-service backend/product-service frontend/src README.md docs
git commit -m "feat: integrate deepseek generation and content audit"
```

