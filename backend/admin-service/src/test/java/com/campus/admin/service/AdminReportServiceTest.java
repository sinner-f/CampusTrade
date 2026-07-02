package com.campus.admin.service;

import com.campus.admin.client.ProductClient;
import com.campus.admin.client.ReportClient;
import com.campus.admin.client.UserClient;
import com.campus.admin.dto.ReportHandleRequest;
import com.campus.admin.entity.AdminOperationLog;
import com.campus.admin.mapper.AdminOperationLogMapper;
import com.campus.admin.service.impl.AdminReportServiceImpl;
import com.campus.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AdminReportServiceTest {
    @Test
    void handleRequiresHandleResult() {
        AdminReportService service = new AdminReportServiceImpl(
            mock(ReportClient.class),
            mock(UserClient.class),
            mock(ProductClient.class),
            mock(AdminOperationLogMapper.class)
        );
        ReportHandleRequest request = new ReportHandleRequest();
        request.setStatus("RESOLVED");

        assertThatThrownBy(() -> service.handle(9L, 5L, request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("处理结果");
    }

    @Test
    void handleUpdatesReportAndWritesOperationLog() {
        ReportClient reportClient = mock(ReportClient.class);
        AdminOperationLogMapper logMapper = mock(AdminOperationLogMapper.class);
        AdminReportService service = new AdminReportServiceImpl(reportClient, mock(UserClient.class), mock(ProductClient.class), logMapper);
        ReportHandleRequest request = new ReportHandleRequest();
        request.setStatus("REJECTED");
        request.setHandleResult("证据不足，驳回举报");

        service.handle(9L, 5L, request);

        verify(reportClient).updateStatus(5L, 9L, "REJECTED", "证据不足，驳回举报");
        ArgumentCaptor<AdminOperationLog> captor = ArgumentCaptor.forClass(AdminOperationLog.class);
        verify(logMapper).insert(captor.capture());
        assertThat(captor.getValue().getOperationType()).isEqualTo("HANDLE_REPORT");
        assertThat(captor.getValue().getTargetId()).isEqualTo(5L);
    }
}
