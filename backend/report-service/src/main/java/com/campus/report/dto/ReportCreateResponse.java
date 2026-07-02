package com.campus.report.dto;

public class ReportCreateResponse {
    private Long reportId;
    private String status;

    public ReportCreateResponse() {
    }

    public ReportCreateResponse(Long reportId, String status) {
        this.reportId = reportId;
        this.status = status;
    }

    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
