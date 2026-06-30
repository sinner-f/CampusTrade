package com.campus.auth.service;

import com.campus.auth.dto.CurrentUserResponse;
import com.campus.auth.dto.LoginRequest;
import com.campus.auth.dto.LoginResponse;
import com.campus.auth.dto.RegisterRequest;
import com.campus.auth.dto.RegisterResponse;
import com.campus.auth.dto.VerificationCodeRequest;

public interface AuthService {
    void sendVerificationCode(VerificationCodeRequest request);
    RegisterResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    CurrentUserResponse getCurrentUser(String authorizationHeader);
    void logout(String authorizationHeader);
}
