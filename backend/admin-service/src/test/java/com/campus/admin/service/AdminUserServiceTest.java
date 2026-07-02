package com.campus.admin.service;

import com.campus.admin.client.UserClient;
import com.campus.admin.entity.AdminOperationLog;
import com.campus.admin.mapper.AdminOperationLogMapper;
import com.campus.admin.service.impl.AdminUserServiceImpl;
import com.campus.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class AdminUserServiceTest {
    @Test
    void banRejectsSelfBan() {
        UserClient userClient = mock(UserClient.class);
        AdminOperationLogMapper logMapper = mock(AdminOperationLogMapper.class);
        AdminUserService service = new AdminUserServiceImpl(userClient, logMapper);

        assertThatThrownBy(() -> service.ban(7L, 7L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("自己");
        verify(userClient, never()).updateStatus(any(), any());
    }

    @Test
    void banUpdatesUserAndWritesOperationLog() {
        UserClient userClient = mock(UserClient.class);
        AdminOperationLogMapper logMapper = mock(AdminOperationLogMapper.class);
        AdminUserService service = new AdminUserServiceImpl(userClient, logMapper);

        service.ban(9L, 18L);

        verify(userClient).updateStatus(18L, "BANNED");
        ArgumentCaptor<AdminOperationLog> captor = ArgumentCaptor.forClass(AdminOperationLog.class);
        verify(logMapper).insert(captor.capture());
        assertThat(captor.getValue().getAdminId()).isEqualTo(9L);
        assertThat(captor.getValue().getOperationType()).isEqualTo("BAN_USER");
        assertThat(captor.getValue().getTargetType()).isEqualTo("USER");
    }
}
