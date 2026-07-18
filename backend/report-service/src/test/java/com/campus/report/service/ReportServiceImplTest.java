package com.campus.report.service;

import com.campus.common.exception.BusinessException;
import com.campus.report.client.MessageClient;
import com.campus.report.client.ProductClient;
import com.campus.report.client.UserClient;
import com.campus.report.dto.ReportCreateRequest;
import com.campus.report.dto.ReportStatusUpdateRequest;
import com.campus.report.entity.Report;
import com.campus.report.mapper.ReportMapper;
import com.campus.report.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportServiceImplTest {
    @Test
    void submitCreatesPendingReportWhenProductExists() {
        ReportMapper reportMapper = mock(ReportMapper.class);
        ProductClient productClient = mock(ProductClient.class);
        when(productClient.exists(88L)).thenReturn(true);
        when(reportMapper.insert(any(Report.class))).thenAnswer(invocation -> {
            invocation.getArgument(0, Report.class).setId(5L);
            return 1;
        });
        ReportService service = service(reportMapper, productClient, mock(UserClient.class), mock(MessageClient.class));

        Long reportId = service.submit(18L, createRequest("PRODUCT", 88L, "商品描述与实物严重不符"));

        assertThat(reportId).isEqualTo(5L);
        ArgumentCaptor<Report> captor = ArgumentCaptor.forClass(Report.class);
        verify(reportMapper).insert(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo("PENDING");
        assertThat(captor.getValue().getReporterId()).isEqualTo(18L);
    }

    @Test
    void submitRejectsDuplicatePendingReport() {
        ReportMapper reportMapper = mock(ReportMapper.class);
        ProductClient productClient = mock(ProductClient.class);
        when(productClient.exists(88L)).thenReturn(true);
        when(reportMapper.selectOne(any())).thenReturn(existingPendingReport());
        ReportService service = service(reportMapper, productClient, mock(UserClient.class), mock(MessageClient.class));

        assertThatThrownBy(() -> service.submit(18L, createRequest("PRODUCT", 88L, "商品描述与实物严重不符")))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("重复");
        verify(reportMapper, never()).insert(any(Report.class));
    }

    @Test
    void updateStatusRequiresHandleResultWhenResolved() {
        ReportMapper reportMapper = mock(ReportMapper.class);
        when(reportMapper.selectById(5L)).thenReturn(existingPendingReport());
        ReportService service = service(reportMapper, mock(ProductClient.class), mock(UserClient.class), mock(MessageClient.class));
        ReportStatusUpdateRequest request = new ReportStatusUpdateRequest();
        request.setStatus("RESOLVED");

        assertThatThrownBy(() -> service.updateStatus(5L, 9L, request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("处理结果");
    }

    @Test
    void handledReportCannotChangeStatusAgain() {
        ReportMapper reportMapper = mock(ReportMapper.class);
        Report handled = existingPendingReport();
        handled.setStatus("RESOLVED");
        when(reportMapper.selectById(5L)).thenReturn(handled);
        ReportService service = service(reportMapper, mock(ProductClient.class), mock(UserClient.class), mock(MessageClient.class));
        ReportStatusUpdateRequest request = new ReportStatusUpdateRequest();
        request.setStatus("REJECTED");
        request.setHandleResult("重新驳回");

        assertThatThrownBy(() -> service.updateStatus(5L, 9L, request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("待处理");
        verify(reportMapper, never()).updateById(any(Report.class));
    }

    private ReportService service(ReportMapper reportMapper, ProductClient productClient, UserClient userClient, MessageClient messageClient) {
        return new ReportServiceImpl(reportMapper, productClient, userClient, messageClient);
    }

    private ReportCreateRequest createRequest(String targetType, Long targetId, String reason) {
        ReportCreateRequest request = new ReportCreateRequest();
        request.setTargetType(targetType);
        request.setTargetId(targetId);
        request.setReason(reason);
        return request;
    }

    private Report existingPendingReport() {
        Report report = new Report();
        report.setId(5L);
        report.setReporterId(18L);
        report.setTargetType("PRODUCT");
        report.setTargetId(88L);
        report.setReason("商品描述与实物严重不符");
        report.setStatus("PENDING");
        return report;
    }
}
