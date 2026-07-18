package com.campus.report.service;

import com.campus.common.result.PageResult;
import com.campus.report.dto.ReportCreateRequest;
import com.campus.report.dto.ReportResponse;
import com.campus.report.dto.ReportStatusUpdateRequest;

public interface ReportService {
    Long submit(Long reporterId, ReportCreateRequest request);
    PageResult<ReportResponse> myReports(Long reporterId, long page, long size);
    PageResult<ReportResponse> list(String status, String targetType, long page, long size);
    ReportResponse detail(Long reportId);
    void updateStatus(Long reportId, Long handlerId, ReportStatusUpdateRequest request);
}
