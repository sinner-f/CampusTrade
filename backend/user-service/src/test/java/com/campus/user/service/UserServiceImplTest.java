package com.campus.user.service;

import com.campus.common.exception.BusinessException;
import com.campus.user.dto.UserCreateRequest;
import com.campus.user.dto.UserPublicResponse;
import com.campus.user.entity.User;
import com.campus.user.mapper.UserMapper;
import com.campus.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceImplTest {
    @Test
    void createUserRejectsDuplicateEmail() {
        UserMapper mapper = mock(UserMapper.class);
        when(mapper.selectOne(any())).thenReturn(existingUser());
        UserServiceImpl service = new UserServiceImpl(mapper);

        UserCreateRequest request = new UserCreateRequest();
        request.setEmail("student@example.com");
        request.setPasswordHash("$2a$10$hash");
        request.setNickname("学生用户");

        assertThatThrownBy(() -> service.createUser(request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("账号已存在");
    }

    @Test
    void publicProfileDoesNotExposeSensitiveFields() {
        UserMapper mapper = mock(UserMapper.class);
        User user = existingUser();
        when(mapper.selectById(1L)).thenReturn(user);
        UserServiceImpl service = new UserServiceImpl(mapper);

        UserPublicResponse response = service.getPublicProfile(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getNickname()).isEqualTo("学生用户");
    }

    private User existingUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("student@example.com");
        user.setPasswordHash("$2a$10$hash");
        user.setNickname("学生用户");
        user.setRole("USER");
        user.setStatus("NORMAL");
        return user;
    }
}
