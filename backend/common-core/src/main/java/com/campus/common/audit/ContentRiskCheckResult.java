package com.campus.common.audit;

public record ContentRiskCheckResult(boolean hasRisk, String word) {
    public static ContentRiskCheckResult none() {
        return new ContentRiskCheckResult(false, null);
    }

    public static ContentRiskCheckResult hit(String word) {
        return new ContentRiskCheckResult(true, word);
    }
}
