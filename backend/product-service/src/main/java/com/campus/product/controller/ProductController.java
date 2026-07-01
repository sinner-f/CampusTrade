package com.campus.product.controller;

import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.product.dto.ProductCreateRequest;
import com.campus.product.dto.ProductCreateResponse;
import com.campus.product.dto.ProductDetailResponse;
import com.campus.product.dto.ProductListItemResponse;
import com.campus.product.dto.ProductQueryRequest;
import com.campus.product.dto.ProductUpdateRequest;
import com.campus.product.service.ProductService;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Result<PageResult<ProductListItemResponse>> list(
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String categoryCode,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        @RequestParam(required = false) String sort,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Long sellerId,
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @RequestHeader(value = "X-User-Role", required = false) String role
    ) {
        ProductQueryRequest request = new ProductQueryRequest();
        request.setPage(page);
        request.setSize(size);
        request.setKeyword(keyword);
        request.setCategoryCode(categoryCode);
        request.setMinPrice(minPrice);
        request.setMaxPrice(maxPrice);
        request.setSort(sort);
        request.setStatus(status);
        request.setSellerId(sellerId);
        return Result.success(productService.list(request, userId, role));
    }

    @GetMapping("/{productId}")
    public Result<ProductDetailResponse> detail(
        @PathVariable Long productId,
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @RequestHeader(value = "X-User-Role", required = false) String role
    ) {
        return Result.success(productService.detail(productId, userId, role));
    }

    @PostMapping
    public Result<ProductCreateResponse> create(
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @RequestBody ProductCreateRequest request
    ) {
        return Result.success(productService.create(request, userId));
    }

    @PutMapping("/{productId}")
    public Result<ProductCreateResponse> update(
        @PathVariable Long productId,
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @RequestHeader(value = "X-User-Role", required = false) String role,
        @RequestBody ProductUpdateRequest request
    ) {
        return Result.success(productService.update(productId, request, userId, role));
    }

    @DeleteMapping("/{productId}")
    public Result<Void> offShelf(
        @PathVariable Long productId,
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @RequestHeader(value = "X-User-Role", required = false) String role
    ) {
        productService.offShelf(productId, userId, role);
        return Result.success(null);
    }

    @PutMapping("/{productId}/sold")
    public Result<Void> markSold(
        @PathVariable Long productId,
        @RequestHeader(value = "X-User-Id", required = false) Long userId
    ) {
        productService.markSold(productId, userId);
        return Result.success(null);
    }
}
