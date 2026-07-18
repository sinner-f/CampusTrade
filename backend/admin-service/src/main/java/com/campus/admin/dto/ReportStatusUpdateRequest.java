package com.campus.admin.dto;

public class ReportStatusUpdateRequest {
    private String status;
    private String handleResult;
    private Long handlerId;

    public ReportStatusUpdateRequest() {
    }

    public ReportStatusUpdateRequest(String status, String handleResult, Long handlerId) {
        this.status = status;
        this.handleResult = handleResult;
        this.handlerId = handlerId;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getHandleResult() { return handleResult; }
    public void setHandleResult(String handleResult) { this.handleResult = handleResult; }
    public Long getHandlerId() { return handlerId; }
    public void setHandlerId(Long handlerId) { this.handlerId = handlerId; }
}
