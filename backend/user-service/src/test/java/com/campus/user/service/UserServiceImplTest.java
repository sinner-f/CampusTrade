package com.campus.user.service;

import com.campus.common.exception.BusinessException;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.result.PageResult;
import com.campus.user.dto.UserCreateRequest;
import com.campus.user.dto.UserInternalResponse;
import com.campus.user.dto.UserPublicResponse;
import com.campus.user.entity.User;
import com.campus.user.mapper.UserMapper;
import com.campus.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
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

    @Test
    void listUsersSupportsStatusAndKeywordFilters() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), User.class);
        UserMapper mapper = mock(UserMapper.class);
        Page<User> page = Page.of(1, 10);
        page.setRecords(java.util.List.of(existingUser()));
        page.setTotal(1);
        when(mapper.selectPage(any(), any())).thenReturn(page);
        UserServiceImpl service = new UserServiceImpl(mapper);

        PageResult<UserInternalResponse> result = service.listUsers("student", "NORMAL", 1, 10);

        assertThat(result.getTotal()).isEqualTo(1);
        ArgumentCaptor<Wrapper<User>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectPage(any(), captor.capture());
        assertThat(captor.getValue().getSqlSegment()).contains("status").contains("email");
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
