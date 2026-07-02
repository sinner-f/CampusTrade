package com.campus.ai.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.ai.dto.AuditContentRequest;
import com.campus.ai.dto.AuditContentResponse;
import com.campus.ai.service.AiAuditService;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/ai")
public class InternalAiController {
    private final AiAuditService auditService;
    private final String internalToken;

    public InternalAiController(AiAuditService auditService,
                                @Value("${security.internal-token}") String internalToken) {
        this.auditService = auditService;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @PostMapping("/audit-content")
    public Result<AuditContentResponse> auditContent(@Valid @RequestBody AuditContentRequest request,
                                                     @RequestHeader(value = "X-Internal-Token", required = false) String token) {
        if (!internalToken.equals(token)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "内部接口凭证无效");
        }
        return Result.success(auditService.audit(request));
    }
}
