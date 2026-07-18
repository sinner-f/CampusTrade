package com.campus.admin.controller;

import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.security.GatewayHeaderValidator;

final class AdminAccessSupport {
    private AdminAccessSupport() {
    }

    static Long requireAdmin(Long userId, String role, String internalToken, GatewayHeaderValidator gatewayHeaders) {
        Long trustedUserId = gatewayHeaders.requireUser(userId, internalToken);
        if (!"ADMIN".equals(gatewayHeaders.requireRole(role, internalToken))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "admin role required");
        }
        return trustedUserId;
    }
}
