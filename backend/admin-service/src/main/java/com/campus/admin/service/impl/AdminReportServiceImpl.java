package com.campus.admin.service.impl;

import com.campus.admin.client.ProductClient;
import com.campus.admin.client.ReportClient;
import com.campus.admin.client.UserClient;
import com.campus.admin.dto.ProductSummaryResponse;
import com.campus.admin.dto.ReportHandleRequest;
import com.campus.admin.dto.ReportSummaryResponse;
import com.campus.admin.dto.UserSummaryResponse;
import com.campus.admin.mapper.AdminOperationLogMapper;
import com.campus.admin.service.AdminReportService;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import static com.campus.admin.service.AdminLogSupport.log;

@Service
public class AdminReportServiceImpl implements AdminReportService {
    private final ReportClient reportClient;
    private final UserClient userClient;
    private final ProductClient productClient;
    private final AdminOperationLogMapper logMapper;

    public AdminReportServiceImpl(ReportClient reportClient,
                                  UserClient userClient,
                                  ProductClient productClient,
                                  AdminOperationLogMapper logMapper) {
        this.reportClient = reportClient;
        this.userClient = userClient;
        this.productClient = productClient;
        this.logMapper = logMapper;
    }

    @Override
    public PageResult<ReportSummaryResponse> list(String status, String targetType, long page, long size) {
        PageResult<ReportSummaryResponse> pageResult = reportClient.list(status, targetType, page, size);
        pageResult.getRecords().forEach(this::fillSummary);
        return pageResult;
    }

    @Override
    public void handle(Long adminId, Long reportId, ReportHandleRequest request) {
        if (request == null || (!"RESOLVED".equals(request.getStatus()) && !"REJECTED".equals(request.getStatus()))) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "举报处理状态不合法");
        }
        String handleResult = request.getHandleResult() == null ? "" : request.getHandleResult().trim();
        if (!StringUtils.hasText(handleResult)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "处理结果不能为空");
        }
        reportClient.updateStatus(reportId, adminId, request.getStatus(), handleResult);
        log(logMapper, adminId, "HANDLE_REPORT", "REPORT", reportId, handleResult);
    }

    private void fillSummary(ReportSummaryResponse report) {
        try {
            UserSummaryResponse reporter = userClient.getUser(report.getReporterId());
            report.setReporterName(reporter.getNickname());
        } catch (RuntimeException ignored) {
            report.setReporterName("用户 " + report.getReporterId());
        }
        try {
            if ("PRODUCT".equals(report.getTargetType())) {
                ProductSummaryResponse product = productClient.getProduct(report.getTargetId());
                report.setTargetSummary(product.getTitle());
            } else if ("USER".equals(report.getTargetType())) {
                UserSummaryResponse user = userClient.getUser(report.getTargetId());
                report.setTargetSummary(user.getNickname());
            } else {
                report.setTargetSummary(report.getTargetType() + " #" + report.getTargetId());
            }
        } catch (RuntimeException ignored) {
            report.setTargetSummary(report.getTargetType() + " #" + report.getTargetId());
        }
    }
}
