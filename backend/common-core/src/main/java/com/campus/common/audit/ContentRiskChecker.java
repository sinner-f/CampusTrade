package com.campus.common.audit;

import java.util.List;

public final class ContentRiskChecker {
    private static final List<String> RISK_WORDS = List.of("违禁", "违法", "枪", "毒品", "诈骗");

    private ContentRiskChecker() {}

    public static ContentRiskCheckResult check(String content) {
        String normalized = content == null ? "" : content.toLowerCase();
        for (String word : RISK_WORDS) {
            if (normalized.contains(word.toLowerCase())) {
                return ContentRiskCheckResult.hit(word);
            }
        }
        return ContentRiskCheckResult.none();
    }
}
