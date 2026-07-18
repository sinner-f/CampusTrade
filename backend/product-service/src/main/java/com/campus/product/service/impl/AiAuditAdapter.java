package com.campus.product.service.impl;

import com.campus.product.client.AiClient;
import com.campus.product.dto.AiAuditResponse;
import com.campus.product.dto.AuditDecision;
import com.campus.common.audit.ContentRiskCheckResult;
import com.campus.common.audit.ContentRiskChecker;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class AiAuditAdapter {
    private final AiClient aiClient;

    public AiAuditAdapter(AiClient aiClient) {
        this.aiClient = aiClient;
    }

    public AuditDecision audit(String title, String description, Long userId, Long targetId) {
        AuditDecision localRisk = localRisk(title, description);
        if (localRisk != null) {
            return localRisk;
        }
        try {
            AiAuditResponse response = aiClient.audit(title, description, userId, targetId);
            String result = normalizeResult(response.getResult());
            String reason = StringUtils.hasText(response.getReason()) ? response.getReason() : "AI 审核完成";
            return new AuditDecision(statusFor(result), result, normalizeRiskLevel(response.getRiskLevel()), reason);
        } catch (RuntimeException ex) {
            return new AuditDecision("PENDING_REVIEW", "ERROR", "UNKNOWN", "AI 审核服务暂时不可用，进入人工审核");
        }
    }

    private AuditDecision localRisk(String title, String description) {
        String content = (title == null ? "" : title) + " " + (description == null ? "" : description);
        ContentRiskCheckResult result = ContentRiskChecker.check(content);
        if (result.hasRisk()) {
            return new AuditDecision("PENDING_REVIEW", "MANUAL_REVIEW", "MEDIUM", "命中本地风险词：" + result.word());
        }
        return null;
    }

    private String normalizeResult(String result) {
        if ("PASS".equals(result) || "MANUAL_REVIEW".equals(result) || "REJECT".equals(result) || "ERROR".equals(result)) {
            return result;
        }
        return "ERROR";
    }

    private String normalizeRiskLevel(String riskLevel) {
        if ("LOW".equals(riskLevel) || "MEDIUM".equals(riskLevel) || "HIGH".equals(riskLevel) || "UNKNOWN".equals(riskLevel)) {
            return riskLevel;
        }
        return "UNKNOWN";
    }

    private String statusFor(String result) {
        return switch (result) {
            case "PASS" -> "ON_SALE";
            case "REJECT" -> "REJECTED";
            case "MANUAL_REVIEW", "ERROR" -> "PENDING_REVIEW";
            default -> "PENDING_REVIEW";
        };
    }
}
