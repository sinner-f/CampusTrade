package com.campus.admin.service;

import com.campus.admin.dto.ReportHandleRequest;
import com.campus.admin.dto.ReportSummaryResponse;
import com.campus.common.result.PageResult;

public interface AdminReportService {
    PageResult<ReportSummaryResponse> list(String status, String targetType, long page, long size);
    void handle(Long adminId, Long reportId, ReportHandleRequest request);
}
