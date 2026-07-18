package com.campus.product.service;

import com.campus.common.result.PageResult;
import com.campus.product.dto.CategoryResponse;
import com.campus.product.dto.ProductCreateRequest;
import com.campus.product.dto.ProductCreateResponse;
import com.campus.product.dto.ProductDetailResponse;
import com.campus.product.dto.ProductListItemResponse;
import com.campus.product.dto.ProductQueryRequest;
import com.campus.product.dto.ProductUpdateRequest;
import java.util.List;

public interface ProductService {
    List<CategoryResponse> listCategories();

    PageResult<ProductListItemResponse> list(ProductQueryRequest request, Long currentUserId, String role);

    ProductDetailResponse detail(Long productId, Long currentUserId, String role);

    ProductCreateResponse create(ProductCreateRequest request, Long userId);

    ProductCreateResponse update(Long productId, ProductUpdateRequest request, Long userId, String role);

    void offShelf(Long productId, Long userId, String role);

    void relist(Long productId, Long userId);

    void markSold(Long productId, Long userId);

    ProductDetailResponse internalDetail(Long productId);

    List<ProductDetailResponse> internalBatch(List<Long> productIds);

    void updateStatus(Long productId, String status);

    void updateStatus(Long productId, String status, String reason);
}
