package com.campus.report.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.security.GatewayHeaderValidator;
import com.campus.report.dto.ReportCreateRequest;
import com.campus.report.dto.ReportCreateResponse;
import com.campus.report.dto.ReportResponse;
import com.campus.report.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {
    private final ReportService reportService;
    private final GatewayHeaderValidator gatewayHeaders;

    public ReportController(ReportService reportService,
                            @Value("${security.internal-token}") String internalToken) {
        this.reportService = reportService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @PostMapping
    public Result<ReportCreateResponse> submit(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestBody ReportCreateRequest request
    ) {
        Long reportId = reportService.submit(gatewayHeaders.requireUser(userId, internalToken), request);
        return Result.success(new ReportCreateResponse(reportId, "PENDING"));
    }

    @GetMapping("/my")
    public Result<PageResult<ReportResponse>> myReports(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size
    ) {
        return Result.success(reportService.myReports(gatewayHeaders.requireUser(userId, internalToken), page, size));
    }
}
