package com.campus.admin.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.admin.dto.ReportHandleRequest;
import com.campus.admin.dto.ReportSummaryResponse;
import com.campus.admin.service.AdminReportService;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.security.GatewayHeaderValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/reports")
public class AdminReportController {
    private final AdminReportService adminReportService;
    private final GatewayHeaderValidator gatewayHeaders;

    public AdminReportController(AdminReportService adminReportService,
                                 @Value("${security.internal-token}") String internalToken) {
        this.adminReportService = adminReportService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @GetMapping
    public Result<PageResult<ReportSummaryResponse>> list(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String targetType,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size
    ) {
        AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        return Result.success(adminReportService.list(status, targetType, page, size));
    }

    @PutMapping("/{reportId}/handle")
    public Result<Void> handle(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable("reportId") Long reportId,
        @RequestBody ReportHandleRequest request
    ) {
        adminId = AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        adminReportService.handle(adminId, reportId, request);
        return Result.success(null);
    }
}
