package com.campus.common.security;


import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;

public class GatewayHeaderValidator {
    private final String internalToken;

    public GatewayHeaderValidator(String internalToken) {
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    public Long requireUser(Long userId, String token) {
        requireTrustedGateway(token);
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未登录");
        }
        return userId;
    }

    public Long optionalUser(Long userId, String token) {
        if (userId == null) {
            return null;
        }
        requireTrustedGateway(token);
        return userId;
    }

    public String requireRole(String role, String token) {
        requireTrustedGateway(token);
        return role;
    }

    public String optionalRole(String role, String token) {
        if (role == null || role.trim().isEmpty()) {
            return null;
        }
        requireTrustedGateway(token);
        return role;
    }

    public void requireTrustedGateway(String token) {
        if (token == null || !internalToken.equals(token)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "invalid gateway credentials");
        }
    }
}
