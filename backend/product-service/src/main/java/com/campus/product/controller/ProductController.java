package com.campus.product.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.security.GatewayHeaderValidator;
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
    private final GatewayHeaderValidator gatewayHeaders;

    public ProductController(ProductService productService,
                             @Value("${security.internal-token}") String internalToken) {
        this.productService = productService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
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
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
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
        return Result.success(productService.list(
            request,
            gatewayHeaders.optionalUser(userId, internalToken),
            gatewayHeaders.optionalRole(role, internalToken)
        ));
    }

    @GetMapping("/{productId}")
    public Result<ProductDetailResponse> detail(
        @PathVariable Long productId,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        return Result.success(productService.detail(
            productId,
            gatewayHeaders.optionalUser(userId, internalToken),
            gatewayHeaders.optionalRole(role, internalToken)
        ));
    }

    @PostMapping
    public Result<ProductCreateResponse> create(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestBody ProductCreateRequest request
    ) {
        return Result.success(productService.create(request, gatewayHeaders.requireUser(userId, internalToken)));
    }

    @PutMapping("/{productId}")
    public Result<ProductCreateResponse> update(
        @PathVariable Long productId,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestBody ProductUpdateRequest request
    ) {
        return Result.success(productService.update(
            productId,
            request,
            gatewayHeaders.requireUser(userId, internalToken),
            gatewayHeaders.requireRole(role, internalToken)
        ));
    }

    @DeleteMapping("/{productId}")
    public Result<Void> offShelf(
        @PathVariable Long productId,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        productService.offShelf(
            productId,
            gatewayHeaders.requireUser(userId, internalToken),
            gatewayHeaders.requireRole(role, internalToken)
        );
        return Result.success(null);
    }

    @PutMapping("/{productId}/sold")
    public Result<Void> markSold(
        @PathVariable Long productId,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        productService.markSold(productId, gatewayHeaders.requireUser(userId, internalToken));
        return Result.success(null);
    }

    @PutMapping("/{productId}/relist")
    public Result<Void> relist(
        @PathVariable Long productId,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        productService.relist(productId, gatewayHeaders.requireUser(userId, internalToken));
        return Result.success(null);
    }
}
