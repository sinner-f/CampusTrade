package com.campus.common.audit;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ContentRiskCheckerTest {
    @Test
    void findsConfiguredRiskWord() {
        ContentRiskCheckResult result = ContentRiskChecker.check("这里有违禁内容");

        assertThat(result.hasRisk()).isTrue();
        assertThat(result.word()).isEqualTo("违禁");
    }

    @Test
    void returnsNoRiskForCleanContent() {
        ContentRiskCheckResult result = ContentRiskChecker.check("二手书桌，正常使用痕迹");

        assertThat(result.hasRisk()).isFalse();
        assertThat(result.word()).isNull();
    }
}
