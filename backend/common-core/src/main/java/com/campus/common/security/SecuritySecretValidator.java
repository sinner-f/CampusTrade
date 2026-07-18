package com.campus.common.security;

public final class SecuritySecretValidator {
    private static final String LOCAL_JWT_SECRET = "local-jwt-secret-local-jwt-secret-local-jwt-secret";
    private static final String LOCAL_INTERNAL_TOKEN = "local-internal-secret";
    private static final int MIN_SECRET_LENGTH = 32;

    private SecuritySecretValidator() {
    }

    public static String requireJwtSecret(String value) {
        return requireConfigured("security.jwt-secret", value, LOCAL_JWT_SECRET);
    }

    public static String requireInternalToken(String value) {
        return requireConfigured("security.internal-token", value, LOCAL_INTERNAL_TOKEN);
    }

    private static String requireConfigured(String propertyName, String value, String forbiddenDefault) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(propertyName + " must be configured");
        }
        String trimmed = value.trim();
        if (forbiddenDefault.equals(trimmed)) {
            throw new IllegalStateException(propertyName + " must not use the local default secret");
        }
        if (trimmed.length() < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(propertyName + " must be at least " + MIN_SECRET_LENGTH + " characters");
        }
        return trimmed;
    }
}
