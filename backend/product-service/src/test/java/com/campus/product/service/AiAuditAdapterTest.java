package com.campus.product.service;

import com.campus.product.client.AiClient;
import com.campus.product.dto.AiAuditResponse;
import com.campus.product.dto.AuditDecision;
import com.campus.product.service.impl.AiAuditAdapter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AiAuditAdapterTest {
    @Test
    void mapsErrorAuditResultToPendingReview() {
        AiClient aiClient = (title, description, userId, targetId) -> {
            AiAuditResponse response = new AiAuditResponse();
            response.setResult("ERROR");
            response.setRiskLevel("UNKNOWN");
            response.setReason("AI 服务暂时不可用");
            return response;
        };
        AiAuditAdapter adapter = new AiAuditAdapter(aiClient);

        AuditDecision decision = adapter.audit("二手书桌", "正常使用痕迹", 18L, null);

        assertThat(decision.getStatus()).isEqualTo("PENDING_REVIEW");
        assertThat(decision.getAuditResult()).isEqualTo("ERROR");
        assertThat(decision.getRiskLevel()).isEqualTo("UNKNOWN");
        assertThat(decision.getReason()).contains("AI 服务暂时不可用");
    }

    @Test
    void aiClientExceptionFallsBackToPendingReview() {
        AiClient aiClient = (title, description, userId, targetId) -> {
            throw new IllegalStateException("connection refused");
        };
        AiAuditAdapter adapter = new AiAuditAdapter(aiClient);

        AuditDecision decision = adapter.audit("二手书桌", "正常使用痕迹", 18L, null);

        assertThat(decision.getStatus()).isEqualTo("PENDING_REVIEW");
        assertThat(decision.getAuditResult()).isEqualTo("ERROR");
        assertThat(decision.getRiskLevel()).isEqualTo("UNKNOWN");
        assertThat(decision.getReason()).contains("AI 审核服务暂时不可用");
    }
}
