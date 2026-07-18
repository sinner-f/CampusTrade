package com.campus.user.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.common.security.GatewayHeaderValidator;
import com.campus.user.dto.UserPublicResponse;
import com.campus.user.dto.UserUpdateRequest;
import com.campus.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;
    private final GatewayHeaderValidator gatewayHeaders;

    public UserController(UserService userService,
                          @Value("${security.internal-token}") String internalToken) {
        this.userService = userService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @GetMapping("/{userId}")
    public Result<UserPublicResponse> getPublicProfile(@PathVariable Long userId) {
        return Result.success(userService.getPublicProfile(userId));
    }

    @PutMapping("/me")
    public Result<UserPublicResponse> updateMe(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) String userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @Valid @RequestBody UserUpdateRequest request
    ) {
        Long currentUserId;
        try {
            currentUserId = userId == null ? null : Long.valueOf(userId);
        } catch (NumberFormatException exception) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "unauthorized");
        }
        return Result.success(userService.updateProfile(gatewayHeaders.requireUser(currentUserId, internalToken), request));
    }
}
