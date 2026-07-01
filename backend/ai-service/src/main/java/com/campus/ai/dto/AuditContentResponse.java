package com.campus.ai.dto;

public class AuditContentResponse {
    private String result;
    private String riskLevel;
    private String reason;
    private String suggestion;

    public AuditContentResponse() {}

    public AuditContentResponse(String result, String riskLevel, String reason, String suggestion) {
        this.result = result;
        this.riskLevel = riskLevel;
        this.reason = reason;
        this.suggestion = suggestion;
    }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
}
