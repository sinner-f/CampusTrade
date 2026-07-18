package com.campus.auth.controller;

import com.campus.auth.dto.CurrentUserResponse;
import com.campus.auth.dto.LoginRequest;
import com.campus.auth.dto.LoginResponse;
import com.campus.auth.dto.RegisterRequest;
import com.campus.auth.dto.RegisterResponse;
import com.campus.auth.dto.VerificationCodeRequest;
import com.campus.auth.service.AuthService;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/verification-code")
    public Result<Void> sendVerificationCode(@RequestBody VerificationCodeRequest request) {
        authService.sendVerificationCode(request);
        return Result.success(null);
    }

    @PostMapping("/register")
    public Result<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @GetMapping("/me")
    public Result<CurrentUserResponse> me(
        @RequestHeader(value = SecurityConstants.AUTHORIZATION_HEADER, required = false) String authorization
    ) {
        return Result.success(authService.getCurrentUser(authorization));
    }

    @PostMapping("/logout")
    public Result<Void> logout(
        @RequestHeader(value = SecurityConstants.AUTHORIZATION_HEADER, required = false) String authorization
    ) {
        authService.logout(authorization);
        return Result.success(null);
    }
}
