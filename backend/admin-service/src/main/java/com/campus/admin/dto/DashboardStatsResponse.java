package com.campus.admin.dto;

public class DashboardStatsResponse {
    private long totalProducts;
    private long pendingReviewCount;
    private long totalUsers;
    private long pendingReportCount;

    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }
    public long getPendingReviewCount() { return pendingReviewCount; }
    public void setPendingReviewCount(long pendingReviewCount) { this.pendingReviewCount = pendingReviewCount; }
    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getPendingReportCount() { return pendingReportCount; }
    public void setPendingReportCount(long pendingReportCount) { this.pendingReportCount = pendingReportCount; }
}
