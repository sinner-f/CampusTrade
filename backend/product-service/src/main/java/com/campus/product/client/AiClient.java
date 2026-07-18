package com.campus.product.client;

import com.campus.product.dto.AiAuditResponse;

@FunctionalInterface
public interface AiClient {
    AiAuditResponse audit(String title, String description, Long userId, Long targetId);
}
