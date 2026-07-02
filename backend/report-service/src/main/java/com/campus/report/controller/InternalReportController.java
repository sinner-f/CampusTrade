package com.campus.report.controller;



import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.report.dto.ReportResponse;
import com.campus.report.dto.ReportStatusUpdateRequest;
import com.campus.report.service.ReportService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/reports")
public class InternalReportController {
    private final ReportService reportService;
    private final String internalToken;

    public InternalReportController(ReportService reportService,
                                    @Value("${security.internal-token}") String internalToken) {
        this.reportService = reportService;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @GetMapping
    public Result<PageResult<ReportResponse>> list(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String targetType,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size
    ) {
        checkToken(token);
        return Result.success(reportService.list(status, targetType, page, size));
    }

    @GetMapping("/{reportId}")
    public Result<ReportResponse> detail(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @PathVariable Long reportId
    ) {
        checkToken(token);
        return Result.success(reportService.detail(reportId));
    }

    @PutMapping("/{reportId}/status")
    public Result<Void> updateStatus(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @PathVariable Long reportId,
        @RequestBody ReportStatusUpdateRequest request
    ) {
        checkToken(token);
        reportService.updateStatus(reportId, request == null ? null : request.getHandlerId(), request);
        return Result.success(null);
    }

    private void checkToken(String token) {
        if (!StringUtils.hasText(token) || !internalToken.equals(token)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "内部访问令牌无效");
        }
    }
}
