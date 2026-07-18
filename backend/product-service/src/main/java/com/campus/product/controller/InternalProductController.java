package com.campus.product.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.product.dto.ProductDetailResponse;
import com.campus.product.dto.StatusUpdateRequest;
import com.campus.product.service.ProductService;
import java.util.List;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/products")
public class InternalProductController {
    private final ProductService productService;
    private final String internalToken;

    public InternalProductController(
        ProductService productService,
        @Value("${security.internal-token}") String internalToken
    ) {
        this.productService = productService;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @GetMapping("/{productId}")
    public Result<ProductDetailResponse> detail(
        @RequestHeader(value = "X-Internal-Token", required = false) String token,
        @PathVariable Long productId
    ) {
        checkInternalToken(token);
        return Result.success(productService.internalDetail(productId));
    }

    @GetMapping("/batch")
    public Result<List<ProductDetailResponse>> batch(
        @RequestHeader(value = "X-Internal-Token", required = false) String token,
        @RequestParam List<Long> ids
    ) {
        checkInternalToken(token);
        return Result.success(productService.internalBatch(ids));
    }

    @PutMapping("/{productId}/status")
    public Result<Void> updateStatus(
        @RequestHeader(value = "X-Internal-Token", required = false) String token,
        @PathVariable Long productId,
        @RequestBody StatusUpdateRequest request
    ) {
        checkInternalToken(token);
        productService.updateStatus(productId, request.getStatus(), request.getReason());
        return Result.success(null);
    }

    private void checkInternalToken(String token) {
        if (!StringUtils.hasText(token) || !internalToken.equals(token)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "内部访问令牌无效");
        }
    }
}
