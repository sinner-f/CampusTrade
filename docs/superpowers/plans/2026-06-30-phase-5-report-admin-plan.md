# 阶段 5：举报与管理后台 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` (recommended) or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 建立平台审核闭环：用户可举报商品/消息/用户，管理员可审核商品、下架商品、封禁/解封用户、处理举报并留下操作日志。

**Architecture:** report-service 独占 `report` 表，admin-service 负责管理端聚合和写入 `admin_operation_log`。admin-service 通过 HTTP 调 user-service、product-service、report-service，不直接跨库查表。Gateway 与 admin-service 双层校验 `ADMIN` 权限。

**Tech Stack:** Spring Boot、MyBatis-Plus、MySQL、HTTP internal clients、React、Axios、TypeScript、shadcn/ui table/form/dialog。

---

## Files

- Create: `backend/report-service/src/main/java/com/campus/report/controller/ReportController.java`
- Create: `backend/report-service/src/main/java/com/campus/report/controller/InternalReportController.java`
- Create: `backend/report-service/src/main/java/com/campus/report/service/ReportService.java`
- Create: `backend/report-service/src/main/java/com/campus/report/entity/Report.java`
- Create: `backend/report-service/src/main/java/com/campus/report/mapper/ReportMapper.java`
- Create: `backend/report-service/src/main/java/com/campus/report/client/ProductClient.java`
- Create: `backend/report-service/src/main/java/com/campus/report/client/MessageClient.java`
- Create: `backend/report-service/src/main/java/com/campus/report/client/UserClient.java`
- Create: `backend/admin-service/src/main/java/com/campus/admin/controller/AdminProductController.java`
- Create: `backend/admin-service/src/main/java/com/campus/admin/controller/AdminUserController.java`
- Create: `backend/admin-service/src/main/java/com/campus/admin/controller/AdminReportController.java`
- Create: `backend/admin-service/src/main/java/com/campus/admin/service/AdminProductService.java`
- Create: `backend/admin-service/src/main/java/com/campus/admin/service/AdminUserService.java`
- Create: `backend/admin-service/src/main/java/com/campus/admin/service/AdminReportService.java`
- Create: `backend/admin-service/src/main/java/com/campus/admin/entity/AdminOperationLog.java`
- Create: `backend/admin-service/src/main/java/com/campus/admin/mapper/AdminOperationLogMapper.java`
- Create: `frontend/src/api/reportApi.ts`
- Create: `frontend/src/api/adminApi.ts`
- Create: `frontend/src/pages/Admin/Dashboard.tsx`
- Create: `frontend/src/pages/Admin/ProductManage.tsx`
- Create: `frontend/src/pages/Admin/UserManage.tsx`
- Create: `frontend/src/pages/Admin/ReportManage.tsx`
- Modify: `frontend/src/pages/ProductDetail/index.tsx`
- Modify: `frontend/src/router/index.tsx`

## Tasks

### Task 1: Report Public APIs

**Endpoint contract:**
- `POST /api/v1/reports`
- `GET /api/v1/reports/my?page=1&size=10`

Create report request:

```json
{
  "targetType": "PRODUCT",
  "targetId": 1001,
  "reason": "商品信息不真实"
}
```

**Implementation detail:**
- [ ] Implement report target types `PRODUCT`, `MESSAGE`, `USER`.
- [ ] Require login for all report APIs.
- [ ] Validate reason 5-255 chars.
- [ ] For `PRODUCT`, call product-service internal API to confirm product exists.
- [ ] For `MESSAGE`, call message-service internal API to confirm message exists and reporter is participant if required.
- [ ] For `USER`, call user-service internal API to confirm target user exists.
- [ ] Insert report with status `PENDING`.
- [ ] Prevent excessive duplicate pending reports from same reporter to same target; return existing pending report or `409` with clear message.
- [ ] `GET /reports/my` returns reporter's report history sorted by created time desc.
- [ ] Add tests for each target type, invalid target, duplicate pending report, and unauthorized access.

### Task 2: Internal Report APIs

**Purpose:** admin-service 不直接访问 report 表，只通过 report-service 内部接口聚合和更新。

**Implementation detail:**
- [ ] Implement `GET /internal/v1/reports/{reportId}`.
- [ ] Implement `GET /internal/v1/reports?page=&size=&status=&targetType=`.
- [ ] Implement `PUT /internal/v1/reports/{reportId}/status`.
- [ ] Require `X-Internal-Token`.
- [ ] Internal list response includes reporter ID, target type, target ID, reason, status, handler ID, handle result, timestamps.
- [ ] Add tests for missing internal token and invalid status transition.

### Task 3: Admin Product Moderation

**Endpoint contract:**
- `GET /api/v1/admin/products?page=1&size=10&status=PENDING_REVIEW`
- `PUT /api/v1/admin/products/{productId}/approve`
- `PUT /api/v1/admin/products/{productId}/reject`
- `PUT /api/v1/admin/products/{productId}/off-shelf`

**Implementation detail:**
- [ ] Gateway requires role `ADMIN` for `/api/v1/admin/**`.
- [ ] admin-service also verifies `X-User-Role=ADMIN`.
- [ ] Product list calls product-service admin/internal list API.
- [ ] Approve maps product to `ON_SALE`.
- [ ] Reject maps product to `REJECTED` and records reason.
- [ ] Off-shelf maps product to `OFF_SHELF` and records reason.
- [ ] Each action writes `admin_operation_log` with admin ID, operation type, target type `PRODUCT`, target ID, content.
- [ ] Add tests for normal user forbidden, approve pending product, reject pending product, off-shelf on-sale product, missing reason for reject/off-shelf.

### Task 4: Admin User Management

**Endpoint contract:**
- `GET /api/v1/admin/users?page=1&size=10&keyword=&status=`
- `PUT /api/v1/admin/users/{userId}/ban`
- `PUT /api/v1/admin/users/{userId}/unban`

**Implementation detail:**
- [ ] Add user-service internal admin list API if not present.
- [ ] User list supports keyword by nickname/email/phone as appropriate.
- [ ] Ban maps status to `BANNED` and records reason.
- [ ] Unban maps status to `NORMAL`.
- [ ] Prevent admin from banning their own account.
- [ ] Optional: prevent non-super admin from banning another admin; if roles are simple, document current behavior.
- [ ] Each action writes `admin_operation_log` with target type `USER`.
- [ ] Add tests for ban normal user, unban banned user, self-ban rejected, normal user forbidden.

### Task 5: Admin Report Handling

**Endpoint contract:**
- `GET /api/v1/admin/reports?page=1&size=10&status=PENDING`
- `PUT /api/v1/admin/reports/{reportId}/handle`

Handle request:

```json
{
  "status": "RESOLVED",
  "handleResult": "已下架违规商品"
}
```

**Implementation detail:**
- [ ] Report list calls report-service internal list API and enriches reporter/target summaries where feasible.
- [ ] Handle accepts `RESOLVED` or `REJECTED`.
- [ ] When resolving a product report, optionally call product-service off-shelf if admin chooses action. Keep first version simple: handle result text plus manual off-shelf action from product admin page.
- [ ] Write handler ID, handled time, handle result.
- [ ] Write `admin_operation_log` target type `REPORT`.
- [ ] Add tests for pending report resolution, reject report, duplicate handle forbidden or idempotent by documented choice.

### Task 6: Frontend Report Entry

**Purpose:** 普通用户能从商品或消息入口提交举报。

**Implementation detail:**
- [ ] Implement `reportApi.createReport` and `reportApi.myReports`.
- [ ] Add report button on product detail for logged-in non-owner users.
- [ ] Use dialog with target type, reason textarea, submit loading state.
- [ ] Redirect anonymous users to login when reporting.
- [ ] Add “我的举报” section in profile or a simple page if route exists.
- [ ] Show success message with report status `PENDING`.

### Task 7: Frontend Admin Console

**Purpose:** 管理员能够完成审核与举报处理演示，不需要复杂运营看板。

**Implementation detail:**
- [ ] Implement `adminApi` methods for products, users, reports.
- [ ] Build `Admin/Dashboard.tsx` with compact stats from available endpoints or simple links if stats are not implemented.
- [ ] Build `ProductManage.tsx` with table, status filter, approve/reject/off-shelf actions, reason dialog.
- [ ] Build `UserManage.tsx` with table, keyword/status filter, ban/unban actions.
- [ ] Build `ReportManage.tsx` with table, status filter, handle dialog.
- [ ] Hide admin nav for non-admin users.
- [ ] Route guard `/admin/**` checks current user role before rendering.
- [ ] Add empty/loading/error states for all admin pages.

## Verification

- [ ] User can submit a product report.
- [ ] User can view their report history.
- [ ] Admin can view pending products and approve/reject/off-shelf.
- [ ] Admin can view users and ban/unban.
- [ ] Admin can view and handle reports.
- [ ] Normal user receives `403` for all admin APIs.
- [ ] Admin actions create `admin_operation_log` rows.
- [ ] Product status changes are visible on user-facing pages.

## Commit

```powershell
git add backend/report-service backend/admin-service backend/user-service backend/product-service frontend/src
git commit -m "feat: add reports and admin moderation"
```

