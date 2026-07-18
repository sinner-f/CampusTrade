# 阶段 1：网关、认证与用户 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` (recommended) or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 打通注册、登录、JWT、当前用户、用户资料和网关鉴权，为所有后续登录态功能提供统一用户上下文。

**Architecture:** 前端只访问 Gateway 的 `/api/v1/auth/**` 和 `/api/v1/users/**`。auth-service 负责验证码、登录、Token；user-service 负责用户账号和资料；Gateway 校验 JWT 并向下游传递用户 ID、角色和内部调用凭证。

**Tech Stack:** Spring Boot、Spring Security、JWT、BCrypt、MyBatis-Plus、MySQL、React、Axios、Zustand 或轻量自建 store。

---

## Files

- Modify: `backend/api-gateway/src/main/java/com/campus/gateway/config/GatewayRouteConfig.java`
- Create: `backend/api-gateway/src/main/java/com/campus/gateway/filter/JwtAuthFilter.java`
- Create: `backend/auth-service/src/main/java/com/campus/auth/controller/AuthController.java`
- Create: `backend/auth-service/src/main/java/com/campus/auth/service/AuthService.java`
- Create: `backend/auth-service/src/main/java/com/campus/auth/security/JwtTokenProvider.java`
- Create: `backend/auth-service/src/main/java/com/campus/auth/client/UserClient.java`
- Create: `backend/user-service/src/main/java/com/campus/user/controller/UserController.java`
- Create: `backend/user-service/src/main/java/com/campus/user/controller/InternalUserController.java`
- Create: `backend/user-service/src/main/java/com/campus/user/service/UserService.java`
- Create: `backend/user-service/src/main/java/com/campus/user/mapper/UserMapper.java`
- Create: `backend/user-service/src/main/java/com/campus/user/entity/User.java`
- Create: `frontend/src/api/authApi.ts`
- Create: `frontend/src/api/userApi.ts`
- Create: `frontend/src/store/authStore.ts`
- Create: `frontend/src/pages/Login/index.tsx`
- Create: `frontend/src/pages/Register/index.tsx`
- Modify: `frontend/src/router/index.tsx`

## Tasks

### Task 1: User Entity and Mapper

**Purpose:** 建立 user-service 的核心数据访问层，后续所有服务都依赖它判断用户是否存在、是否被封禁、是否为管理员。

**Request/response contracts:**
- Public user response: `id`, `nickname`, `avatar`, `status`, `createdAt`.
- Current user response: `id`, `nickname`, `avatar`, `role`, `status`, `contact`.
- Internal user response: includes `email`, `phone`, `passwordHash`, `role`, `status`.

**Implementation detail:**
- [ ] Map `user_account` to `User` with fields `id`, `email`, `phone`, `passwordHash`, `nickname`, `avatar`, `contact`, `role`, `status`, `createdAt`, `updatedAt`.
- [ ] Add `UserMapper` extending MyBatis-Plus `BaseMapper<User>`.
- [ ] Add service methods: `createUser`, `findByAccount`, `findPublicById`, `findInternalById`, `updateProfile`, `updateStatus`.
- [ ] Test duplicate email/phone with code `409`.
- [ ] Test banned/deleted users cannot be treated as login-ready.
- [ ] Add validation: nickname 2-30 chars, contact max 100 chars, avatar must start with `/uploads/avatars/` or be default.
- [ ] Add mapper XML only for custom queries; use MyBatis-Plus methods for simple CRUD.
- [ ] Run:

```powershell
cd backend
mvn -pl user-service test
```

Expected: user-service tests pass.

### Task 2: Internal User APIs

**Purpose:** 让 auth、product、message、report、admin 后续都通过 HTTP 获取用户信息，满足“服务间不能直接调用 Java 方法或跨表查询”的架构约束。

**Endpoints:**
- `POST /internal/v1/users`
- `GET /internal/v1/users/{userId}`
- `GET /internal/v1/users/by-account?account=...`
- `PUT /internal/v1/users/{userId}/status`

**Implementation detail:**
- [ ] Implement `POST /internal/v1/users` for auth-service registration.
- [ ] Implement `GET /internal/v1/users/{userId}` for downstream user lookup.
- [ ] Implement `GET /internal/v1/users/by-account` for login lookup.
- [ ] Implement `PUT /internal/v1/users/{userId}/status` for admin use.
- [ ] Require `X-Internal-Token` on internal APIs.
- [ ] Test missing internal token returns `403`.
- [ ] Test unknown user returns `404`.
- [ ] Test status update accepts only `NORMAL`, `BANNED`, `DELETED`.
- [ ] Ensure public controller never returns `passwordHash`.

### Task 3: Auth APIs

**Purpose:** 完成登录闭环，并为 Gateway 提供可验证的 JWT。

**Endpoints:**
- `POST /api/v1/auth/verification-code`
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`
- `POST /api/v1/auth/logout`

**Implementation detail:**
- [ ] Implement `POST /api/v1/auth/verification-code` with development-mode code persistence in `auth_verification_code`.
- [ ] Implement `POST /api/v1/auth/register` using verification code, BCrypt password, and user-service internal create API.
- [ ] Implement `POST /api/v1/auth/login` using user-service account lookup and BCrypt check.
- [ ] Implement `GET /api/v1/auth/me` by resolving JWT subject and querying user-service.
- [ ] Implement `POST /api/v1/auth/logout` by writing the token to `auth_token_blacklist`.
- [ ] Verification code scenes must include at least `REGISTER`.
- [ ] Login rejects `BANNED` and `DELETED` users with friendly messages.
- [ ] Token response includes `token`, `expireAt`, and compact user object.
- [ ] Logout is idempotent: repeated logout returns success if token is already blacklisted.
- [ ] Add tests for wrong password, duplicate registration, expired code, and invalid code.
- [ ] Run:

```powershell
cd backend
mvn -pl auth-service test
```

Expected: auth-service tests pass.

### Task 4: JWT Provider and Gateway Filter

**Purpose:** 把认证从业务服务中前置到 Gateway，让下游通过可信请求头拿用户上下文。

**Public routes:**
- `POST /api/v1/auth/verification-code`
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/users/{userId}`
- `GET /api/v1/categories`
- `GET /api/v1/products`
- `GET /api/v1/products/{productId}`

**Implementation detail:**
- [ ] Implement JWT creation with subject `userId`, role claim, issue time, and expiration.
- [ ] Implement token parsing and expiry validation.
- [ ] Gateway allows public routes: register, login, verification-code, category list, product list, product detail, public user info.
- [ ] Gateway rejects protected routes without valid `Authorization: Bearer <token>`.
- [ ] Gateway adds internal headers for downstream: `X-User-Id`, `X-User-Role`, `X-Internal-Token`.
- [ ] Admin routes require role `ADMIN`.
- [ ] Gateway maps auth failures to unified `{ code: 401, message, data: null }`.
- [ ] Gateway maps role failures to `{ code: 403, message, data: null }`.
- [ ] Add tests or smoke commands for no token, malformed token, expired token, and normal admin route access.

### Task 5: User Public and Profile APIs

**Purpose:** 支持商品详情、私信和个人中心展示用户信息。

**Implementation detail:**
- [ ] Implement `GET /api/v1/users/{userId}` without requiring login.
- [ ] Implement `PUT /api/v1/users/me` requiring login.
- [ ] Enforce only current user can update their profile.
- [ ] Validate nickname length, avatar URL prefix, and contact length.
- [ ] Profile update should not allow role/status/password changes.
- [ ] Public user info should hide contact unless product detail explicitly needs seller contact in later business logic.
- [ ] Return `404` for deleted users if the document chooses to hide them; otherwise return minimal `DELETED` profile. Record this choice in `docs/接口文档.md`.

### Task 6: Frontend Auth Flow

**Purpose:** 让用户可以实际完成注册登录，同时让后续页面复用登录状态、路由保护和请求头注入。

**Implementation detail:**
- [ ] Implement `authApi.ts`: `sendVerificationCode`, `register`, `login`, `me`, `logout`.
- [ ] Implement `userApi.ts`: `getUser`, `updateMe`.
- [ ] Implement `authStore.ts` with `token`, `user`, `login`, `loadMe`, `logout`.
- [ ] Build login and register pages with form validation and friendly API error messages.
- [ ] Add route guard for publish, messages, profile, favorites, and admin pages.
- [ ] Ensure Axios attaches `Authorization` when token exists.
- [ ] Add loading and disabled states to prevent duplicate submits.
- [ ] On `401`, clear token and redirect to `/login` for protected pages.
- [ ] After login, return user to the originally requested protected route.
- [ ] Hide admin navigation unless `user.role === "ADMIN"`.
- [ ] Add a simple profile edit form if not deferred to a later profile phase; otherwise keep API ready and document UI deferment.

## Verification

- [ ] Register a new email user through frontend.
- [ ] Login returns token and current user.
- [ ] Refreshing frontend restores current user from `/auth/me`.
- [ ] Logout clears frontend token and invalidates backend token.
- [ ] Normal user receives `403` for `/api/v1/admin/**`.
- [ ] Missing JWT receives `401` for protected routes.
- [ ] Browser refresh keeps login state if token is valid.
- [ ] Banned user cannot login.

## Commit

```powershell
git add backend/api-gateway backend/auth-service backend/user-service frontend/src
git commit -m "feat: add gateway auth and user profile"
```
