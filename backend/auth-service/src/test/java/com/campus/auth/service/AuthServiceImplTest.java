package com.campus.auth.service;

import com.campus.auth.client.UserClient;
import com.campus.auth.dto.LoginRequest;
import com.campus.auth.dto.LoginResponse;
import com.campus.auth.dto.VerificationCodeRequest;
import com.campus.auth.entity.VerificationCode;
import com.campus.auth.dto.UserInternalResponse;
import com.campus.auth.mapper.TokenBlacklistMapper;
import com.campus.auth.mapper.VerificationCodeMapper;
import com.campus.auth.security.JwtTokenProvider;
import com.campus.auth.service.impl.AuthServiceImpl;
import com.campus.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentCaptor;

class AuthServiceImplTest {
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void loginRejectsWrongPassword() {
        UserClient userClient = mock(UserClient.class);
        when(userClient.getByAccount(eq("student@example.com"))).thenReturn(user("NORMAL"));
        AuthService service = authService(userClient);

        LoginRequest request = new LoginRequest();
        request.setAccount("student@example.com");
        request.setPassword("wrong-password");

        assertThatThrownBy(() -> service.login(request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("账号或密码错误");
    }

    @Test
    void loginRejectsBannedUser() {
        UserClient userClient = mock(UserClient.class);
        when(userClient.getByAccount(eq("student@example.com"))).thenReturn(user("BANNED"));
        AuthService service = authService(userClient);

        LoginRequest request = new LoginRequest();
        request.setAccount("student@example.com");
        request.setPassword("password123");

        assertThatThrownBy(() -> service.login(request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("账号状态不可用");
    }

    @Test
    void loginReturnsTokenAndCurrentUser() {
        UserClient userClient = mock(UserClient.class);
        when(userClient.getByAccount(eq("student@example.com"))).thenReturn(user("NORMAL"));
        AuthService service = authService(userClient);

        LoginRequest request = new LoginRequest();
        request.setAccount("student@example.com");
        request.setPassword("password123");

        LoginResponse response = service.login(request);

        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getUser().getId()).isEqualTo(9L);
        assertThat(response.getUser().getRole()).isEqualTo("USER");
    }

    @Test
    void sendVerificationCodeGeneratesRandomSixDigitCode() {
        VerificationCodeMapper verificationCodeMapper = mock(VerificationCodeMapper.class);
        AuthService service = authService(mock(UserClient.class), verificationCodeMapper);
        VerificationCodeRequest request = new VerificationCodeRequest();
        request.setEmail("student@example.com");

        service.sendVerificationCode(request);

        ArgumentCaptor<VerificationCode> captor = ArgumentCaptor.forClass(VerificationCode.class);
        verify(verificationCodeMapper).insert(captor.capture());
        assertThat(captor.getValue().getCode()).matches("\\d{6}");
        assertThat(captor.getValue().getCode()).isNotEqualTo("123456");
    }

    private AuthService authService(UserClient userClient) {
        return authService(userClient, mock(VerificationCodeMapper.class));
    }

    private AuthService authService(UserClient userClient, VerificationCodeMapper verificationCodeMapper) {
        return new AuthServiceImpl(
            verificationCodeMapper,
            mock(TokenBlacklistMapper.class),
            userClient,
            passwordEncoder,
            new JwtTokenProvider("test-secret-test-secret-test-secret-test-secret", 3600)
        );
    }

    private UserInternalResponse user(String status) {
        UserInternalResponse user = new UserInternalResponse();
        user.setId(9L);
        user.setEmail("student@example.com");
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setNickname("学生用户");
        user.setRole("USER");
        user.setStatus(status);
        return user;
    }
}
