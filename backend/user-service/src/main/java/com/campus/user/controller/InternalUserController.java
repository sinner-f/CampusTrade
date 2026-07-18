package com.campus.user.controller;



import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.user.dto.UserCreateRequest;
import com.campus.user.dto.UserInternalResponse;
import com.campus.user.dto.UserStatusUpdateRequest;
import com.campus.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;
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
@RequestMapping("/internal/v1/users")
public class InternalUserController {
    private final UserService userService;
    private final String internalToken;

    public InternalUserController(UserService userService,
                                  @Value("${security.internal-token}") String internalToken) {
        this.userService = userService;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @PostMapping
    public Result<UserInternalResponse> createUser(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @Valid @RequestBody UserCreateRequest request
    ) {
        checkInternalToken(token);
        return Result.success(userService.createUser(request));
    }

    @GetMapping
    public Result<PageResult<UserInternalResponse>> listUsers(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @RequestParam(value = "keyword", required = false) String keyword,
        @RequestParam(value = "status", required = false) String status,
        @RequestParam(value = "page", defaultValue = "1") long page,
        @RequestParam(value = "size", defaultValue = "10") long size
    ) {
        checkInternalToken(token);
        return Result.success(userService.listUsers(keyword, status, page, size));
    }

    @GetMapping("/{userId}")
    public Result<UserInternalResponse> getInternalProfile(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @PathVariable Long userId
    ) {
        checkInternalToken(token);
        return Result.success(userService.getInternalProfile(userId));
    }

    @GetMapping("/by-account")
    public Result<UserInternalResponse> getByAccount(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @RequestParam(value = "account") String account
    ) {
        checkInternalToken(token);
        return Result.success(userService.getByAccount(account));
    }

    @PutMapping("/{userId}/status")
    public Result<UserInternalResponse> updateStatus(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @PathVariable Long userId,
        @Valid @RequestBody UserStatusUpdateRequest request
    ) {
        checkInternalToken(token);
        return Result.success(userService.updateStatus(userId, request.getStatus()));
    }

    private void checkInternalToken(String token) {
        if (!StringUtils.hasText(token) || !internalToken.equals(token)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "内部访问令牌无效");
        }
    }
}
