package com.campus.admin.service.impl;

import com.campus.admin.client.ProductClient;
import com.campus.admin.client.ReportClient;
import com.campus.admin.client.UserClient;
import com.campus.admin.dto.DashboardStatsResponse;
import com.campus.admin.service.DashboardService;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {
    private final ProductClient productClient;
    private final UserClient userClient;
    private final ReportClient reportClient;

    public DashboardServiceImpl(ProductClient productClient, UserClient userClient, ReportClient reportClient) {
        this.productClient = productClient;
        this.userClient = userClient;
        this.reportClient = reportClient;
    }

    @Override
    public DashboardStatsResponse stats() {
        DashboardStatsResponse response = new DashboardStatsResponse();
        response.setTotalProducts(productClient.list(null, null, 1, 1).getTotal());
        response.setPendingReviewCount(productClient.list("PENDING_REVIEW", null, 1, 1).getTotal());
        response.setTotalUsers(userClient.list(null, null, 1, 1).getTotal());
        response.setPendingReportCount(reportClient.list("PENDING", null, 1, 1).getTotal());
        return response;
    }
}
