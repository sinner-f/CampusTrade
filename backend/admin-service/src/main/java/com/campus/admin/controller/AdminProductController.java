package com.campus.admin.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.admin.dto.AdminReasonRequest;
import com.campus.admin.dto.ProductSummaryResponse;
import com.campus.admin.service.AdminProductService;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.security.GatewayHeaderValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/products")
public class AdminProductController {
    private final AdminProductService adminProductService;
    private final GatewayHeaderValidator gatewayHeaders;

    public AdminProductController(AdminProductService adminProductService,
                                  @Value("${security.internal-token}") String internalToken) {
        this.adminProductService = adminProductService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @GetMapping
    public Result<PageResult<ProductSummaryResponse>> list(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String keyword,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size
    ) {
        AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        return Result.success(adminProductService.list(status, keyword, page, size));
    }

    @PutMapping("/{productId}/approve")
    public Result<Void> approve(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable("productId") Long productId
    ) {
        adminId = AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        adminProductService.approve(adminId, productId);
        return Result.success(null);
    }

    @PutMapping("/{productId}/reject")
    public Result<Void> reject(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable("productId") Long productId,
        @RequestBody(required = false) AdminReasonRequest request
    ) {
        adminId = AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        adminProductService.reject(adminId, productId, request == null ? null : request.getReason());
        return Result.success(null);
    }

    @PutMapping("/{productId}/off-shelf")
    public Result<Void> offShelf(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable("productId") Long productId,
        @RequestBody(required = false) AdminReasonRequest request
    ) {
        adminId = AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        adminProductService.offShelf(adminId, productId, request == null ? null : request.getReason());
        return Result.success(null);
    }
}
