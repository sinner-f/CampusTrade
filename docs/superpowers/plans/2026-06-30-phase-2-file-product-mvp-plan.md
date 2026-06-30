# 阶段 2：文件与商品 MVP Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` (recommended) or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现商品市场核心链路：游客浏览商品，登录用户上传图片、发布商品、编辑商品、下架商品、标记已售。

**Architecture:** file-service 独占本地文件写入和 `file_record`；product-service 独占商品、分类、商品图片和审核记录。前端先上传图片获得 `/uploads/**` URL，再把 URL 数组随商品表单提交。AI 审核在阶段 4 前使用本地通过/人工审核适配器。

**Tech Stack:** Spring Boot、Multipart Upload、MyBatis-Plus、MySQL JSON/text image storage、React、Axios、shadcn/ui form controls。

---

## Files

- Create: `backend/file-service/src/main/java/com/campus/file/controller/FileController.java`
- Create: `backend/file-service/src/main/java/com/campus/file/service/FileStorageService.java`
- Create: `backend/file-service/src/main/java/com/campus/file/service/impl/LocalFileStorageServiceImpl.java`
- Create: `backend/file-service/src/main/java/com/campus/file/util/FileTypeValidator.java`
- Create: `backend/file-service/src/main/java/com/campus/file/util/FileNameUtils.java`
- Create: `backend/product-service/src/main/java/com/campus/product/controller/ProductController.java`
- Create: `backend/product-service/src/main/java/com/campus/product/controller/CategoryController.java`
- Create: `backend/product-service/src/main/java/com/campus/product/service/ProductService.java`
- Create: `backend/product-service/src/main/java/com/campus/product/client/UserClient.java`
- Create: `backend/product-service/src/main/java/com/campus/product/client/FileClient.java`
- Create: `frontend/src/api/fileApi.ts`
- Create: `frontend/src/api/productApi.ts`
- Create: `frontend/src/types/product.ts`
- Create: `frontend/src/components/product/ProductCard.tsx`
- Create: `frontend/src/components/product/ProductSearchBar.tsx`
- Create: `frontend/src/components/product/ProductImageUpload.tsx`
- Create: `frontend/src/components/product/ProductForm.tsx`
- Create: `frontend/src/pages/Home/index.tsx`
- Create: `frontend/src/pages/ProductList/index.tsx`
- Create: `frontend/src/pages/ProductDetail/index.tsx`
- Create: `frontend/src/pages/ProductPublish/index.tsx`
- Create: `frontend/src/pages/ProductEdit/index.tsx`

## Tasks

### Task 1: File Upload Backend

**Purpose:** 所有图片只能通过 file-service 写入本地磁盘，其他服务只保存 URL。

**Endpoint contract:**
```http
POST /api/v1/files/upload
Content-Type: multipart/form-data
file=<image>
type=product|avatar
```

Response data:
```json
{
  "url": "/uploads/products/2026/06/uuid.jpg",
  "filename": "uuid.jpg",
  "size": 102400,
  "contentType": "image/jpeg"
}
```

**Implementation detail:**
- [ ] Implement `POST /api/v1/files/upload` accepting multipart field `file` and `type`.
- [ ] Allow only `type=product` or `type=avatar`.
- [ ] Reject files larger than 5MB.
- [ ] Allow extensions and MIME types: `jpg`, `jpeg`, `png`, `webp`.
- [ ] Save product images under `uploads/products/yyyy/MM/uuid.ext`; save avatars under `uploads/avatars/uuid.ext`.
- [ ] Insert `file_record` with original name, stored name, URL, size, MIME, uploader ID.
- [ ] Implement `GET /api/v1/files/info?url=...`.
- [ ] Implement internal file info endpoint `GET /internal/v1/files/info?url=...` requiring `X-Internal-Token`.
- [ ] Never use the original filename as a disk path.
- [ ] Normalize Windows paths to returned URL format `/uploads/...`.
- [ ] Reject empty files and extension/MIME mismatches.
- [ ] Add upload root config with sane defaults for Windows and Linux.
- [ ] Run:

```powershell
cd backend
mvn -pl file-service test
```

Expected: upload validation tests pass.

### Task 2: Product Domain Backend

**Purpose:** 建立商品市场的核心业务模型和状态流转。

**Endpoint contract:**
- `GET /api/v1/categories`
- `GET /api/v1/products?page=1&size=10&keyword=&categoryCode=&minPrice=&maxPrice=&sort=&status=`
- `GET /api/v1/products/{productId}`
- `POST /api/v1/products`
- `PUT /api/v1/products/{productId}`
- `DELETE /api/v1/products/{productId}`
- `PUT /api/v1/products/{productId}/sold`

**Implementation detail:**
- [ ] Implement category list from `product_category`.
- [ ] Implement product query with `page`, `size`, `keyword`, `categoryCode`, `minPrice`, `maxPrice`, `sort`, `status`.
- [ ] Implement product detail with seller summary and image list.
- [ ] Implement create product requiring current user.
- [ ] Implement update product requiring owner or admin.
- [ ] Implement off-shelf requiring owner or admin.
- [ ] Implement mark sold requiring owner.
- [ ] Store product image URLs in `product_image` and return cover image in list response.
- [ ] Use product status values `ON_SALE`, `PENDING_REVIEW`, `REJECTED`, `OFF_SHELF`, `SOLD`.
- [ ] Validate title 2-80 chars, description 5-2000 chars, price `0.01-999999.99`, category exists, condition is allowed, images count 1-6.
- [ ] Only show `ON_SALE` by default to visitors; owner/admin views can include other statuses.
- [ ] Sort options: `NEWEST`, `PRICE_ASC`, `PRICE_DESC`.
- [ ] Detail endpoint returns seller summary but not private account fields.
- [ ] Off-shelf uses `OFF_SHELF` instead of physical delete.
- [ ] Editing a `SOLD` product is forbidden unless admin explicitly off-shelves it.

### Task 3: Cross-Service Validation

**Purpose:** 保持服务边界清晰，商品服务不直接查用户表或文件表。

**Implementation detail:**
- [ ] Product create/update calls file-service `GET /internal/v1/files/info` for each image URL.
- [ ] Product create/update calls user-service internal API to ensure seller status is `NORMAL`.
- [ ] Before AI service is implemented, add local audit adapter: normal content becomes `ON_SALE`; content containing seeded risk words becomes `PENDING_REVIEW`.
- [ ] Record product audit decision in `product_audit_log`.
- [ ] Add timeouts for user/file internal clients.
- [ ] If file-service is unavailable, return `502` and do not create product.
- [ ] If user-service says seller is banned, return `403`.
- [ ] If any image URL does not belong to the current uploader, either reject it or document why cross-user image reuse is allowed. Prefer rejection.
- [ ] Preserve audit reason so admin can see why a product is pending.

### Task 4: Frontend API and Types

**Purpose:** 前端 API 层保持薄而稳定，页面不直接拼 HTTP 请求细节。

**Implementation detail:**
- [ ] Implement `fileApi.uploadImage(file, type)`.
- [ ] Implement `productApi.getCategories`, `listProducts`, `getProduct`, `createProduct`, `updateProduct`, `offShelfProduct`, `markSold`.
- [ ] Define `Product`, `ProductListItem`, `Category`, `ProductStatus`, `ProductCondition`, `ProductFormValue`.
- [ ] Ensure request errors show `message` from unified response.
- [ ] Use `PageResult<ProductListItem>` for list responses.
- [ ] Keep enum display labels in `utils/constants.ts`, not scattered across pages.
- [ ] Convert price inputs to numbers before API submission.
- [ ] Keep uploaded image URLs in form state; do not submit raw files with product create.

### Task 5: Product Pages

**Purpose:** 让游客和卖家都能完成核心商品流程。

**Implementation detail:**
- [ ] Build `Home` and `ProductList` using product list API and search bar.
- [ ] Build `ProductCard` with cover, title, price, category, condition, seller, status.
- [ ] Build `ProductDetail` with image gallery, seller info, status, and owner actions.
- [ ] Build `ProductImageUpload` with max 6 images and per-file upload progress.
- [ ] Build `ProductForm` shared by publish and edit pages.
- [ ] Add publish/edit route guards.
- [ ] Add empty state for no products.
- [ ] Add skeleton/loading state for list and detail.
- [ ] Add pagination controls using `page`, `size`, `total`, `pages`.
- [ ] Show owner actions only when current user is product seller.
- [ ] Use confirm dialog for off-shelf and mark-sold actions.
- [ ] Prevent publish submit until title, description, category, condition, price, and at least one image are valid.

## Verification

- [ ] Visitor can browse category list, product list, and product detail.
- [ ] Logged-in user can upload 1-6 product images.
- [ ] Oversized or invalid image types are rejected with friendly messages.
- [ ] Logged-in user can publish a product and see it in list/detail.
- [ ] Seller can edit, off-shelf, and mark sold.
- [ ] Non-owner cannot edit or off-shelf another user's product.
- [ ] Product list returns in under 500ms with demo data.
- [ ] Browser smoke path: list -> detail -> login -> publish -> detail -> edit -> mark sold.

## Commit

```powershell
git add backend/file-service backend/product-service frontend/src
git commit -m "feat: add file upload and product marketplace mvp"
```
