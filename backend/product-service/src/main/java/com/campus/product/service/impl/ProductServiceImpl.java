package com.campus.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.product.client.FileClient;
import com.campus.product.client.UserClient;
import com.campus.product.dto.AuditDecision;
import com.campus.product.dto.CategoryResponse;
import com.campus.product.dto.FileInfoResponse;
import com.campus.product.dto.ProductCreateRequest;
import com.campus.product.dto.ProductCreateResponse;
import com.campus.product.dto.ProductDetailResponse;
import com.campus.product.dto.ProductListItemResponse;
import com.campus.product.dto.ProductQueryRequest;
import com.campus.product.dto.ProductUpdateRequest;
import com.campus.product.dto.SellerSummary;
import com.campus.product.dto.UserInternalResponse;
import com.campus.product.entity.Product;
import com.campus.product.entity.ProductAuditLog;
import com.campus.product.entity.ProductCategory;
import com.campus.product.entity.ProductImage;
import com.campus.product.mapper.ProductAuditLogMapper;
import com.campus.product.mapper.ProductCategoryMapper;
import com.campus.product.mapper.ProductImageMapper;
import com.campus.product.mapper.ProductMapper;
import com.campus.product.service.ProductService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ProductServiceImpl implements ProductService {
    private static final Set<String> STATUSES = Set.of("ON_SALE", "PENDING_REVIEW", "REJECTED", "OFF_SHELF", "SOLD");
    private static final Set<String> CONDITIONS = Set.of("NEW", "LIKE_NEW", "GOOD", "NORMAL");

    private final ProductMapper productMapper;
    private final ProductImageMapper productImageMapper;
    private final ProductAuditLogMapper productAuditLogMapper;
    private final ProductCategoryMapper productCategoryMapper;
    private final UserClient userClient;
    private final FileClient fileClient;
    private final AiAuditAdapter auditAdapter;

    public ProductServiceImpl(ProductMapper productMapper,
                              ProductImageMapper productImageMapper,
                              ProductAuditLogMapper productAuditLogMapper,
                              ProductCategoryMapper productCategoryMapper,
                              UserClient userClient,
                              FileClient fileClient,
                              AiAuditAdapter auditAdapter) {
        this.productMapper = productMapper;
        this.productImageMapper = productImageMapper;
        this.productAuditLogMapper = productAuditLogMapper;
        this.productCategoryMapper = productCategoryMapper;
        this.userClient = userClient;
        this.fileClient = fileClient;
        this.auditAdapter = auditAdapter;
    }

    @Override
    public List<CategoryResponse> listCategories() {
        return productCategoryMapper.selectEnabledOrdered().stream().map(this::toCategory).toList();
    }

    @Override
    public PageResult<ProductListItemResponse> list(ProductQueryRequest request, Long currentUserId, String role) {
        long page = Math.max(1, request.getPage());
        long size = Math.min(50, Math.max(1, request.getSize()));
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(request.getStatus())) {
            wrapper.eq(Product::getStatus, request.getStatus());
        } else if (!"ADMIN".equals(role) && !isQueryingOwnProducts(request, currentUserId)) {
            wrapper.eq(Product::getStatus, "ON_SALE");
        }
        if (request.getSellerId() != null) {
            wrapper.eq(Product::getSellerId, request.getSellerId());
        }
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like(Product::getTitle, request.getKeyword())
                .or()
                .like(Product::getDescription, request.getKeyword()));
        }
        if (StringUtils.hasText(request.getCategoryCode())) {
            wrapper.eq(Product::getCategoryCode, request.getCategoryCode());
        }
        if (request.getMinPrice() != null) {
            wrapper.ge(Product::getPrice, request.getMinPrice());
        }
        if (request.getMaxPrice() != null) {
            wrapper.le(Product::getPrice, request.getMaxPrice());
        }
        applySort(wrapper, request.getSort());

        Page<Product> productPage = productMapper.selectPage(Page.of(page, size), wrapper);
        List<ProductListItemResponse> records = productPage.getRecords().stream().map(this::toListItem).toList();
        return PageResult.of(records, productPage.getCurrent(), productPage.getSize(), productPage.getTotal());
    }

    @Override
    public ProductDetailResponse detail(Long productId, Long currentUserId, String role) {
        Product product = mustFind(productId);
        if (!"ON_SALE".equals(product.getStatus()) && !canManage(product, currentUserId, role)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }
        return toDetail(product);
    }

    @Override
    @Transactional
    public ProductCreateResponse create(ProductCreateRequest request, Long userId) {
        requireLogin(userId);
        validateRequest(request);
        ensureNormalSeller(userId);
        validateImages(request.getImageUrls(), userId);
        AuditDecision decision = auditAdapter.audit(request.getTitle(), request.getDescription(), userId, null);

        Product product = new Product();
        copyRequest(product, request);
        product.setSellerId(userId);
        product.setStatus(decision.getStatus());
        product.setAuditResult(decision.getAuditResult());
        product.setAuditReason(decision.getReason());
        product.setViewCount(0);
        product.setFavoriteCount(0);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.insert(product);
        insertImages(product.getId(), request.getImageUrls());
        insertAuditLog(product.getId(), decision);
        return toCreateResponse(product, decision);
    }

    @Override
    @Transactional
    public ProductCreateResponse update(Long productId, ProductUpdateRequest request, Long userId, String role) {
        requireLogin(userId);
        Product product = mustFind(productId);
        if (!canManage(product, userId, role)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "没有权限操作该商品");
        }
        if ("SOLD".equals(product.getStatus()) && !"ADMIN".equals(role)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "已售商品不能编辑");
        }
        validateRequest(request);
        ensureNormalSeller(product.getSellerId());
        validateImages(request.getImageUrls(), product.getSellerId());
        AuditDecision decision = auditAdapter.audit(request.getTitle(), request.getDescription(), product.getSellerId(), productId);
        copyRequest(product, request);
        product.setStatus(decision.getStatus());
        product.setAuditResult(decision.getAuditResult());
        product.setAuditReason(decision.getReason());
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
        productImageMapper.delete(new LambdaQueryWrapper<ProductImage>().eq(ProductImage::getProductId, productId));
        insertImages(productId, request.getImageUrls());
        insertAuditLog(productId, decision);
        return toCreateResponse(product, decision);
    }

    @Override
    public void offShelf(Long productId, Long userId, String role) {
        requireLogin(userId);
        Product product = mustFind(productId);
        if (!canManage(product, userId, role)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "没有权限操作该商品");
        }
        product.setStatus("OFF_SHELF");
        product.setOffShelfAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
    }

    @Override
    public void relist(Long productId, Long userId) {
        requireLogin(userId);
        Product product = mustFind(productId);
        if (!product.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "没有权限操作该商品");
        }
        if (!"OFF_SHELF".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有下架商品可以重新上架");
        }
        product.setStatus("ON_SALE");
        product.setOffShelfAt(null);
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
    }

    @Override
    public void markSold(Long productId, Long userId) {
        requireLogin(userId);
        Product product = mustFind(productId);
        if (!product.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有卖家可以标记已售");
        }
        product.setStatus("SOLD");
        product.setSoldAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
    }

    @Override
    public ProductDetailResponse internalDetail(Long productId) {
        return toDetail(mustFind(productId));
    }

    @Override
    public List<ProductDetailResponse> internalBatch(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        return productMapper.selectBatchIds(productIds).stream().map(this::toDetail).toList();
    }

    @Override
    public void updateStatus(Long productId, String status) {
        updateStatus(productId, status, null);
    }

    @Override
    public void updateStatus(Long productId, String status, String reason) {
        if (!STATUSES.contains(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品状态不合法");
        }
        Product product = mustFind(productId);
        product.setStatus(status);
        if (StringUtils.hasText(reason)) {
            product.setAuditReason(reason.trim());
        }
        if ("OFF_SHELF".equals(status)) {
            product.setOffShelfAt(LocalDateTime.now());
        } else if ("ON_SALE".equals(status)) {
            product.setOffShelfAt(null);
            product.setSoldAt(null);
        } else if ("SOLD".equals(status)) {
            product.setSoldAt(LocalDateTime.now());
        }
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
    }

    private void validateRequest(ProductCreateRequest request) {
        if (request == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品信息不能为空");
        }
        String title = request.getTitle() == null ? "" : request.getTitle().trim();
        String description = request.getDescription() == null ? "" : request.getDescription().trim();
        if (title.length() < 2 || title.length() > 80) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "标题长度需为 2-80 个字符");
        }
        if (description.length() < 5 || description.length() > 2000) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "描述长度需为 5-2000 个字符");
        }
        BigDecimal price = request.getPrice();
        if (price == null || price.compareTo(new BigDecimal("0.01")) < 0 || price.compareTo(new BigDecimal("999999.99")) > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "价格不合法");
        }
        if (!CONDITIONS.contains(request.getCondition())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "成色不合法");
        }
        if (!productCategoryMapper.existsEnabledByCode(request.getCategoryCode())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类不存在");
        }
        if (request.getImageUrls() == null || request.getImageUrls().isEmpty() || request.getImageUrls().size() > 6) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片数量需为 1-6 张");
        }
    }

    private void validateImages(List<String> imageUrls, Long sellerId) {
        for (String url : imageUrls) {
            FileInfoResponse file = fileClient.getInfo(url);
            if (file == null || !"NORMAL".equals(file.getStatus()) || !"PRODUCT_IMAGE".equals(file.getFileType())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "商品图片不存在或状态不可用");
            }
            if (!sellerId.equals(file.getUploaderId())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "图片不属于当前用户");
            }
        }
    }

    private void ensureNormalSeller(Long sellerId) {
        UserInternalResponse seller = userClient.getUser(sellerId);
        if (seller == null || !"NORMAL".equals(seller.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号状态不可发布商品");
        }
    }

    private void insertImages(Long productId, List<String> imageUrls) {
        for (int i = 0; i < imageUrls.size(); i++) {
            ProductImage image = new ProductImage();
            image.setProductId(productId);
            image.setUrl(imageUrls.get(i));
            image.setSortOrder(i);
            image.setCreatedAt(LocalDateTime.now());
            productImageMapper.insert(image);
        }
    }

    private void insertAuditLog(Long productId, AuditDecision decision) {
        ProductAuditLog log = new ProductAuditLog();
        log.setProductId(productId);
        log.setAuditType("AI");
        log.setAuditResult(decision.getAuditResult());
        log.setRiskLevel(decision.getRiskLevel());
        log.setReason(decision.getReason());
        log.setCreatedAt(LocalDateTime.now());
        productAuditLogMapper.insert(log);
    }

    private Product mustFind(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }
        return product;
    }

    private void requireLogin(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }

    private boolean canManage(Product product, Long userId, String role) {
        return product.getSellerId().equals(userId) || "ADMIN".equals(role);
    }

    private boolean isQueryingOwnProducts(ProductQueryRequest request, Long currentUserId) {
        return currentUserId != null && currentUserId.equals(request.getSellerId());
    }

    private void copyRequest(Product product, ProductCreateRequest request) {
        product.setTitle(request.getTitle().trim());
        product.setDescription(request.getDescription().trim());
        product.setPrice(request.getPrice());
        product.setCategoryCode(request.getCategoryCode());
        product.setConditionLevel(request.getCondition());
    }

    private ProductCreateResponse toCreateResponse(Product product, AuditDecision decision) {
        ProductCreateResponse response = new ProductCreateResponse();
        response.setProductId(product.getId());
        response.setStatus(product.getStatus());
        response.setAuditResult(decision.getAuditResult());
        response.setAuditReason(decision.getReason());
        return response;
    }

    private ProductListItemResponse toListItem(Product product) {
        ProductListItemResponse response = new ProductListItemResponse();
        response.setId(product.getId());
        response.setSellerId(product.getSellerId());
        response.setTitle(product.getTitle());
        response.setPrice(product.getPrice());
        response.setCategoryCode(product.getCategoryCode());
        response.setCategoryName(categoryName(product.getCategoryCode()));
        response.setCondition(product.getConditionLevel());
        response.setStatus(product.getStatus());
        response.setCreatedAt(product.getCreatedAt());
        List<ProductImage> images = productImageMapper.selectByProductId(product.getId());
        response.setCoverImage(images.isEmpty() ? null : images.get(0).getUrl());
        response.setSeller(toSellerSummary(userClient.getUser(product.getSellerId())));
        return response;
    }

    private ProductDetailResponse toDetail(Product product) {
        ProductDetailResponse response = new ProductDetailResponse();
        response.setId(product.getId());
        response.setSellerId(product.getSellerId());
        response.setTitle(product.getTitle());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setCategoryCode(product.getCategoryCode());
        response.setCategoryName(categoryName(product.getCategoryCode()));
        response.setCondition(product.getConditionLevel());
        response.setStatus(product.getStatus());
        response.setAuditResult(product.getAuditResult());
        response.setAuditReason(product.getAuditReason());
        response.setViewCount(product.getViewCount());
        response.setFavoriteCount(product.getFavoriteCount());
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());
        response.setImages(productImageMapper.selectByProductId(product.getId()).stream().map(ProductImage::getUrl).toList());
        response.setSeller(toSellerSummary(userClient.getUser(product.getSellerId())));
        return response;
    }

    private String categoryName(String code) {
        List<ProductCategory> categories = productCategoryMapper.selectEnabledOrdered();
        Map<String, ProductCategory> byCode = categories.stream().collect(Collectors.toMap(ProductCategory::getCode, Function.identity(), (a, b) -> a));
        ProductCategory category = byCode.get(code);
        return category == null ? code : category.getName();
    }

    private SellerSummary toSellerSummary(UserInternalResponse user) {
        SellerSummary summary = new SellerSummary();
        if (user != null) {
            summary.setId(user.getId());
            summary.setNickname(user.getNickname());
            summary.setAvatar(user.getAvatar());
            summary.setRole(user.getRole());
        }
        return summary;
    }

    private CategoryResponse toCategory(ProductCategory category) {
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setCode(category.getCode());
        response.setSortOrder(category.getSortOrder());
        return response;
    }

    private void applySort(LambdaQueryWrapper<Product> wrapper, String sort) {
        if ("PRICE_ASC".equals(sort)) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("PRICE_DESC".equals(sort)) {
            wrapper.orderByDesc(Product::getPrice);
        } else {
            wrapper.orderByDesc(Product::getCreatedAt);
        }
    }
}
