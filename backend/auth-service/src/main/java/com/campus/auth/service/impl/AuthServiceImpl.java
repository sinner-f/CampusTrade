package com.campus.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.auth.client.UserClient;
import com.campus.auth.dto.CurrentUserResponse;
import com.campus.auth.dto.LoginRequest;
import com.campus.auth.dto.LoginResponse;
import com.campus.auth.dto.RegisterRequest;
import com.campus.auth.dto.RegisterResponse;
import com.campus.auth.dto.UserCreateRequest;
import com.campus.auth.dto.UserInternalResponse;
import com.campus.auth.dto.VerificationCodeRequest;
import com.campus.auth.entity.TokenBlacklist;
import com.campus.auth.entity.VerificationCode;
import com.campus.auth.mapper.TokenBlacklistMapper;
import com.campus.auth.mapper.VerificationCodeMapper;
import com.campus.auth.security.JwtTokenProvider;
import com.campus.auth.service.AuthService;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import io.jsonwebtoken.Claims;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {
    private static final String REGISTER_SCENE = "REGISTER";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final VerificationCodeMapper verificationCodeMapper;
    private final TokenBlacklistMapper tokenBlacklistMapper;
    private final UserClient userClient;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(VerificationCodeMapper verificationCodeMapper,
                           TokenBlacklistMapper tokenBlacklistMapper,
                           UserClient userClient,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider) {
        this.verificationCodeMapper = verificationCodeMapper;
        this.tokenBlacklistMapper = tokenBlacklistMapper;
        this.userClient = userClient;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public void sendVerificationCode(VerificationCodeRequest request) {
        Target target = resolveTarget(request.getEmail(), request.getPhone());
        VerificationCode code = new VerificationCode();
        code.setTargetType(target.type);
        code.setTarget(target.value);
        code.setCode(generateCode());
        code.setScene(StringUtils.hasText(request.getScene()) ? request.getScene() : REGISTER_SCENE);
        code.setStatus("UNUSED");
        code.setExpireAt(LocalDateTime.now().plusMinutes(10));
        verificationCodeMapper.insert(code);
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {
        Target target = resolveTarget(request.getEmail(), request.getPhone());
        VerificationCode code = verificationCodeMapper.selectOne(new LambdaQueryWrapper<VerificationCode>()
            .eq(VerificationCode::getTargetType, target.type)
            .eq(VerificationCode::getTarget, target.value)
            .eq(VerificationCode::getScene, REGISTER_SCENE)
            .eq(VerificationCode::getStatus, "UNUSED")
            .orderByDesc(VerificationCode::getCreatedAt)
            .last("LIMIT 1"));
        if (code == null || code.getExpireAt().isBefore(LocalDateTime.now()) || !code.getCode().equals(request.getVerificationCode())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "验证码错误或已过期");
        }

        code.setStatus("USED");
        code.setUsedAt(LocalDateTime.now());
        verificationCodeMapper.updateById(code);

        UserCreateRequest userRequest = new UserCreateRequest();
        userRequest.setEmail("EMAIL".equals(target.type) ? target.value : null);
        userRequest.setPhone("PHONE".equals(target.type) ? target.value : null);
        userRequest.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        userRequest.setNickname(request.getNickname());
        userRequest.setRole("USER");
        userRequest.setRegisterType(target.type);
        UserInternalResponse user = userClient.createUser(userRequest);
        return new RegisterResponse(user.getId());
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        UserInternalResponse user;
        try {
            user = userClient.getByAccount(request.getAccount());
        } catch (BusinessException exception) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "账号或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "账号或密码错误");
        }
        if (!"NORMAL".equals(user.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号状态不可用");
        }

        LoginResponse response = new LoginResponse();
        response.setToken(jwtTokenProvider.generateToken(user));
        response.setUser(toCurrentUser(user));
        return response;
    }

    @Override
    public CurrentUserResponse getCurrentUser(String authorizationHeader) {
        Claims claims = parseUsableClaims(authorizationHeader);
        return toCurrentUser(userClient.getById(jwtTokenProvider.getUserId(claims)));
    }

    @Override
    public void logout(String authorizationHeader) {
        Claims claims = parseToken(authorizationHeader);
        String jti = jwtTokenProvider.getJti(claims);
        TokenBlacklist existing = tokenBlacklistMapper.selectOne(new LambdaQueryWrapper<TokenBlacklist>()
            .eq(TokenBlacklist::getTokenJti, jti)
            .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        TokenBlacklist blacklist = new TokenBlacklist();
        blacklist.setTokenJti(jti);
        blacklist.setUserId(jwtTokenProvider.getUserId(claims));
        blacklist.setExpireAt(jwtTokenProvider.getExpireAt(claims));
        tokenBlacklistMapper.insert(blacklist);
    }

    private Claims parseUsableClaims(String authorizationHeader) {
        Claims claims = parseToken(authorizationHeader);
        TokenBlacklist existing = tokenBlacklistMapper.selectOne(new LambdaQueryWrapper<TokenBlacklist>()
            .eq(TokenBlacklist::getTokenJti, jwtTokenProvider.getJti(claims))
            .last("LIMIT 1"));
        if (existing != null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录已失效");
        }
        return claims;
    }

    private Claims parseToken(String authorizationHeader) {
        if (!StringUtils.hasText(authorizationHeader) || !authorizationHeader.startsWith(SecurityConstants.BEARER_PREFIX)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未登录");
        }
        try {
            String token = authorizationHeader.substring(SecurityConstants.BEARER_PREFIX.length());
            return jwtTokenProvider.parse(token);
        } catch (RuntimeException exception) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录已失效");
        }
    }

    private CurrentUserResponse toCurrentUser(UserInternalResponse user) {
        CurrentUserResponse response = new CurrentUserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setContact(user.getContact());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        return response;
    }

    private Target resolveTarget(String email, String phone) {
        if (StringUtils.hasText(email)) {
            return new Target("EMAIL", email);
        }
        if (StringUtils.hasText(phone)) {
            return new Target("PHONE", phone);
        }
        throw new BusinessException(ResultCode.BAD_REQUEST, "邮箱或手机号至少填写一个");
    }

    private String generateCode() {
        return String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
    }

    private static class Target {
        private final String type;
        private final String value;

        private Target(String type, String value) {
            this.type = type;
            this.value = value;
        }
    }
}
