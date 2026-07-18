package com.campus.ai.service;

import com.campus.ai.dto.AuditContentRequest;
import com.campus.ai.dto.AuditContentResponse;

public interface AiAuditService {
    AuditContentResponse audit(AuditContentRequest request);
}
