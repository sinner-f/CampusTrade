# 阶段 3：收藏、个人中心与私信 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` (recommended) or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 完成用户留存与买卖沟通功能：收藏/取消收藏、我的收藏、个人中心、会话创建、消息列表、发送消息、标记已读和未读数。

**Architecture:** favorite-service 独占 `favorite` 表，通过 HTTP 调 user-service 和 product-service 校验用户与商品。message-service 独占 `conversation`、`message_record`，通过 HTTP 调 user-service 和 product-service 校验买家、卖家和商品。前端通过 Gateway 调 `/api/v1/favorites/**` 与 `/api/v1/conversations/**`，本阶段默认使用手动刷新或轮询，不实现 WebSocket。

**Tech Stack:** Spring Boot、MyBatis-Plus、MySQL、HTTP internal clients、React、Axios、TypeScript、shadcn/ui。

---

## Files

- Create: `backend/favorite-service/src/main/java/com/campus/favorite/controller/FavoriteController.java`
- Create: `backend/favorite-service/src/main/java/com/campus/favorite/service/FavoriteService.java`
- Create: `backend/favorite-service/src/main/java/com/campus/favorite/service/impl/FavoriteServiceImpl.java`
- Create: `backend/favorite-service/src/main/java/com/campus/favorite/client/UserClient.java`
- Create: `backend/favorite-service/src/main/java/com/campus/favorite/client/ProductClient.java`
- Create: `backend/favorite-service/src/main/java/com/campus/favorite/entity/Favorite.java`
- Create: `backend/favorite-service/src/main/java/com/campus/favorite/mapper/FavoriteMapper.java`
- Create: `backend/message-service/src/main/java/com/campus/message/controller/ConversationController.java`
- Create: `backend/message-service/src/main/java/com/campus/message/controller/MessageController.java`
- Create: `backend/message-service/src/main/java/com/campus/message/service/ConversationService.java`
- Create: `backend/message-service/src/main/java/com/campus/message/service/MessageService.java`
- Create: `backend/message-service/src/main/java/com/campus/message/client/UserClient.java`
- Create: `backend/message-service/src/main/java/com/campus/message/client/ProductClient.java`
- Create: `backend/message-service/src/main/java/com/campus/message/entity/Conversation.java`
- Create: `backend/message-service/src/main/java/com/campus/message/entity/Message.java`
- Create: `frontend/src/api/favoriteApi.ts`
- Create: `frontend/src/api/messageApi.ts`
- Create: `frontend/src/types/favorite.ts`
- Create: `frontend/src/types/message.ts`
- Create: `frontend/src/store/messageStore.ts`
- Create: `frontend/src/pages/Favorite/index.tsx`
- Create: `frontend/src/pages/Profile/index.tsx`
- Create: `frontend/src/pages/Message/ConversationList.tsx`
- Create: `frontend/src/pages/Message/MessageDetail.tsx`
- Create: `frontend/src/components/message/ChatBubble.tsx`
- Create: `frontend/src/components/message/MessageInput.tsx`
- Modify: `frontend/src/components/product/ProductCard.tsx`
- Modify: `frontend/src/pages/ProductDetail/index.tsx`
- Modify: `frontend/src/router/index.tsx`

## Tasks

### Task 1: Favorite Backend

**Purpose:** 让用户保存感兴趣商品，并在个人中心或收藏页快速回访。

**Endpoint contract:**
- `POST /api/v1/favorites/{productId}`
- `DELETE /api/v1/favorites/{productId}`
- `GET /api/v1/favorites?page=1&size=10`

**Implementation detail:**
- [ ] Implement `Favorite` entity mapped to `favorite`.
- [ ] Implement `FavoriteMapper` with unique lookup by `user_id + product_id`.
- [ ] Implement `POST /favorites/{productId}` requiring login.
- [ ] If favorite already exists, return success with `favorited=true` instead of failing hard; this keeps button retries idempotent.
- [ ] Implement `DELETE /favorites/{productId}` requiring login.
- [ ] If favorite does not exist, return success with `favorited=false` to make repeated clicks safe.
- [ ] Implement `GET /favorites` returning paged products enriched with product summary from product-service.
- [ ] Validate product exists and is visible before favoriting.
- [ ] Reject favoriting own off-shelf/rejected products unless product-service explicitly allows owner view. Prefer only favoriting visible `ON_SALE` products.
- [ ] Add tests for duplicate favorite, cancel nonexistent favorite, banned user, and product not found.

**Verification command:**

```powershell
cd backend
mvn -pl favorite-service test
```

Expected: favorite-service tests pass.

### Task 2: Product Favorite State Integration

**Purpose:** 商品列表和详情需要知道“当前用户是否已收藏”，但游客仍可浏览。

**Implementation detail:**
- [ ] Add product-service internal API for batch product summary by IDs if favorite list needs it.
- [ ] Add optional `favorited` field in product detail/list responses when current user is present; if too costly, provide frontend separate favorite status query.
- [ ] Ensure anonymous requests still return product list without favorite state.
- [ ] Update Gateway route for `/api/v1/favorites/**`.
- [ ] Add integration test: logged-in user favorites product, product detail shows favorite state or favorite page shows the product.

### Task 3: Conversation Backend

**Purpose:** 买家从商品详情发起和卖家的会话，并复用同一商品、同一买卖双方的当前联系轮次。

**Endpoint contract:**
- `POST /api/v1/conversations`
- `GET /api/v1/conversations`

Create conversation request:

```json
{
  "productId": 1001,
  "sellerId": 1
}
```

**Implementation detail:**
- [ ] Implement `Conversation` entity mapped to `conversation`.
- [ ] Implement `ConversationMapper` with lookup by `product_id`, `buyer_id`, `seller_id`, `contact_round`.
- [ ] `POST /conversations` requires login and treats current user as buyer.
- [ ] Reject self-contact where buyer ID equals seller ID.
- [ ] Call product-service internal API to verify product exists, is `ON_SALE`, and seller matches request.
- [ ] Call user-service internal API to verify buyer and seller are `NORMAL`.
- [ ] If active conversation exists, return it; otherwise create a new one.
- [ ] `GET /conversations` returns conversations where current user is buyer or seller, sorted by `last_msg_at` desc then `updated_at` desc.
- [ ] Include product summary, peer user summary, last message preview, unread count, and updated time.
- [ ] Add tests for self-contact, missing product, banned seller, existing conversation reuse, and list sort order.

### Task 4: Message Backend

**Purpose:** 支持会话内文字消息、历史分页和已读处理。

**Endpoint contract:**
- `GET /api/v1/conversations/{conversationId}/messages?page=1&size=20`
- `POST /api/v1/conversations/{conversationId}/messages`
- `PUT /api/v1/conversations/{conversationId}/read`

Send message request:

```json
{
  "content": "你好，请问还在吗？"
}
```

**Implementation detail:**
- [ ] Implement `Message` entity mapped to `message_record`.
- [ ] Send message requires current user to be buyer or seller in the conversation.
- [ ] Determine receiver ID from conversation participants.
- [ ] Validate content is 1-500 chars after trimming.
- [ ] Save message with `message_type=TEXT`, `is_read=0`.
- [ ] Update conversation `last_message_id`, `last_msg_preview`, `last_msg_at`, `updated_at`.
- [ ] Increment receiver unread count: `buyer_unread` or `seller_unread`.
- [ ] Message list requires participant access and returns ascending chronological messages for the requested page.
- [ ] Mark read sets unread messages received by current user to read and resets corresponding conversation unread counter.
- [ ] Add tests for non-participant access, empty message, unread increment, mark-read reset, and pagination.

**Verification command:**

```powershell
cd backend
mvn -pl message-service test
```

Expected: message-service tests pass.

### Task 5: Frontend Favorite UI

**Purpose:** 用户能从商品卡片、商品详情和收藏页完成收藏管理。

**Implementation detail:**
- [ ] Implement `favoriteApi.favorite(productId)`, `favoriteApi.unfavorite(productId)`, `favoriteApi.listFavorites(params)`.
- [ ] Add favorite button to `ProductCard` and `ProductDetail`.
- [ ] If user is not logged in and clicks favorite, redirect to `/login` with return URL.
- [ ] Prevent duplicate clicks while request is in flight.
- [ ] Show active/inactive favorite state.
- [ ] Build `Favorite/index.tsx` with pagination, empty state, and product cards.
- [ ] Add favorite page route guard.
- [ ] Add smoke check: login -> favorite product -> view favorites -> unfavorite -> empty or updated list.

### Task 6: Frontend Profile UI

**Purpose:** 个人中心集中展示资料、已发布商品和收藏入口。

**Implementation detail:**
- [ ] Build `Profile/index.tsx` using `/auth/me`, `/users/me` update API, product list filtered by current seller if endpoint exists.
- [ ] If seller product filter is not yet available, add product-service support for `sellerId` only for current user/admin usage.
- [ ] Add profile edit form for nickname, avatar URL, and contact.
- [ ] Show user role/status badges.
- [ ] Show tabs or sections: published products, favorites shortcut, account information.
- [ ] Handle `BANNED` status display gracefully, even though banned users should not perform protected actions.

### Task 7: Frontend Message UI

**Purpose:** 买家和卖家可以通过站内私信完成线下交易前沟通。

**Implementation detail:**
- [ ] Implement `messageApi.createConversation`, `listConversations`, `listMessages`, `sendMessage`, `markRead`.
- [ ] Add “联系卖家” button on product detail for logged-in non-owner users.
- [ ] On click, call `createConversation` then navigate to `/messages/:conversationId`.
- [ ] Build `ConversationList` with peer nickname, product title, last message, unread badge, updated time.
- [ ] Build `MessageDetail` with chronological chat bubbles and text input.
- [ ] Mark conversation read when opening detail.
- [ ] Poll current conversation every 10-15 seconds only while page is visible, or provide a manual refresh button if avoiding polling.
- [ ] Add loading, empty, and send-failure states.
- [ ] Keep WebSocket code out of this phase unless explicitly promoted.

## Verification

- [ ] Logged-in user can favorite/unfavorite a product from card and detail.
- [ ] Favorite list displays favorited products with pagination.
- [ ] Buyer can create a conversation from product detail.
- [ ] Buyer and seller can exchange text messages.
- [ ] Unread counts increment and reset after mark-read.
- [ ] Non-participants cannot read or send messages in a conversation.
- [ ] Self-contact is rejected.
- [ ] Frontend refresh does not lose conversation route state.

## Commit

```powershell
git add backend/favorite-service backend/message-service backend/product-service frontend/src
git commit -m "feat: add favorites profile and private messages"
```

