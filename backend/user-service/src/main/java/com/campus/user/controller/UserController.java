package com.campus.user.controller;

import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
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
import org.springframework.util.StringUtils;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}")
    public Result<UserPublicResponse> getPublicProfile(@PathVariable Long userId) {
        return Result.success(userService.getPublicProfile(userId));
    }

    @PutMapping("/me")
    public Result<UserPublicResponse> updateMe(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) String userId,
        @Valid @RequestBody UserUpdateRequest request
    ) {
        if (!StringUtils.hasText(userId)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未登录");
        }
        return Result.success(userService.updateProfile(Long.valueOf(userId), request));
    }
}
