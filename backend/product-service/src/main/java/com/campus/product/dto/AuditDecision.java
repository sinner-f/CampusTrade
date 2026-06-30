package com.campus.product.dto;

public class AuditDecision {
    private String status;
    private String auditResult;
    private String riskLevel;
    private String reason;

    public AuditDecision(String status, String auditResult, String riskLevel, String reason) {
        this.status = status;
        this.auditResult = auditResult;
        this.riskLevel = riskLevel;
        this.reason = reason;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAuditResult() { return auditResult; }
    public void setAuditResult(String auditResult) { this.auditResult = auditResult; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
