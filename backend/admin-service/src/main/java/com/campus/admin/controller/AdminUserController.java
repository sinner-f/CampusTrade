package com.campus.admin.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.admin.dto.UserSummaryResponse;
import com.campus.admin.service.AdminUserService;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.security.GatewayHeaderValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {
    private final AdminUserService adminUserService;
    private final GatewayHeaderValidator gatewayHeaders;

    public AdminUserController(AdminUserService adminUserService,
                               @Value("${security.internal-token}") String internalToken) {
        this.adminUserService = adminUserService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @GetMapping
    public Result<PageResult<UserSummaryResponse>> list(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size
    ) {
        AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        return Result.success(adminUserService.list(keyword, status, page, size));
    }

    @PutMapping("/{userId}/ban")
    public Result<Void> ban(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable("userId") Long userId
    ) {
        adminId = AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        adminUserService.ban(adminId, userId);
        return Result.success(null);
    }

    @PutMapping("/{userId}/unban")
    public Result<Void> unban(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable("userId") Long userId
    ) {
        adminId = AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        adminUserService.unban(adminId, userId);
        return Result.success(null);
    }
}
