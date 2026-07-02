package com.campus.common.security;

import com.campus.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GatewayHeaderValidatorTest {
    private final GatewayHeaderValidator validator =
        new GatewayHeaderValidator("internal-token-with-at-least-thirty-two-chars");

    @Test
    void rejectsUserHeaderWithoutTrustedGatewayToken() {
        assertThatThrownBy(() -> validator.requireUser(42L, null))
            .isInstanceOf(BusinessException.class)
            .extracting("code")
            .isEqualTo(403);
    }

    @Test
    void rejectsOptionalSpoofedUserHeaderWithoutTrustedGatewayToken() {
        assertThatThrownBy(() -> validator.optionalUser(42L, null))
            .isInstanceOf(BusinessException.class)
            .extracting("code")
            .isEqualTo(403);
    }

    @Test
    void allowsAnonymousOptionalUserWhenNoUserHeaderIsPresent() {
        assertThat(validator.optionalUser(null, null)).isNull();
    }

    @Test
    void acceptsTrustedUserHeader() {
        assertThat(validator.requireUser(42L, "internal-token-with-at-least-thirty-two-chars")).isEqualTo(42L);
    }
}
