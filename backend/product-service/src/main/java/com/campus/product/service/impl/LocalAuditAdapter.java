package com.campus.product.service.impl;

import com.campus.product.dto.AuditDecision;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class LocalAuditAdapter {
    private static final List<String> RISK_WORDS = List.of("违禁", "违法", "枪", "毒品", "诈骗");

    public AuditDecision audit(String title, String description) {
        String content = ((title == null ? "" : title) + " " + (description == null ? "" : description)).toLowerCase();
        for (String word : RISK_WORDS) {
            if (content.contains(word.toLowerCase())) {
                return new AuditDecision("PENDING_REVIEW", "MANUAL_REVIEW", "MEDIUM", "命中本地风险词：" + word);
            }
        }
        return new AuditDecision("ON_SALE", "PASS", "LOW", "本地审核通过");
    }
}
