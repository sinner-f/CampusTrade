package com.campus.admin.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.admin.dto.DashboardStatsResponse;
import com.campus.admin.service.DashboardService;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.Result;
import com.campus.common.security.GatewayHeaderValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminDashboardController {
    private final DashboardService dashboardService;
    private final GatewayHeaderValidator gatewayHeaders;

    public AdminDashboardController(DashboardService dashboardService,
                                    @Value("${security.internal-token}") String internalToken) {
        this.dashboardService = dashboardService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @GetMapping("/dashboard")
    public Result<DashboardStatsResponse> stats(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long adminId,
        @RequestHeader(value = SecurityConstants.USER_ROLE_HEADER, required = false) String role,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        AdminAccessSupport.requireAdmin(adminId, role, internalToken, gatewayHeaders);
        return Result.success(dashboardService.stats());
    }
}
