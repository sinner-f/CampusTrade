package com.campus.admin.client;

import com.campus.common.result.PageResult;
import com.campus.admin.dto.ReportSummaryResponse;

public interface ReportClient {
    PageResult<ReportSummaryResponse> list(String status, String targetType, long page, long size);
    ReportSummaryResponse getReport(Long reportId);
    void updateStatus(Long reportId, Long handlerId, String status, String handleResult);
}
