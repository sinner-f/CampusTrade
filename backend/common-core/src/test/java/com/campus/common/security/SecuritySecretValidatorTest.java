package com.campus.common.security;


import com.campus.common.security.SecuritySecretValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SecuritySecretValidatorTest {
    @Test
    void rejectsKnownLocalJwtSecret() {
        assertThatThrownBy(() -> SecuritySecretValidator.requireJwtSecret("local-jwt-secret-local-jwt-secret-local-jwt-secret"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("security.jwt-secret");
    }

    @Test
    void rejectsKnownLocalInternalToken() {
        assertThatThrownBy(() -> SecuritySecretValidator.requireInternalToken("local-internal-secret"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("security.internal-token");
    }

    @Test
    void acceptsStrongSecrets() {
        assertThat(SecuritySecretValidator.requireJwtSecret("jwt-secret-with-at-least-thirty-two-chars"))
            .isEqualTo("jwt-secret-with-at-least-thirty-two-chars");
        assertThat(SecuritySecretValidator.requireInternalToken("internal-token-with-at-least-thirty-two-chars"))
            .isEqualTo("internal-token-with-at-least-thirty-two-chars");
    }
}
