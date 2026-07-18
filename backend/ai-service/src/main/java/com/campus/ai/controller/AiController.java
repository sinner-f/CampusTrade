package com.campus.ai.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.ai.dto.AuditContentRequest;
import com.campus.ai.dto.AuditContentResponse;
import com.campus.ai.dto.GenerateDescriptionRequest;
import com.campus.ai.dto.GenerateDescriptionResponse;
import com.campus.ai.service.AiAuditService;
import com.campus.ai.service.AiGenerateService;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.common.security.GatewayHeaderValidator;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {
    private final AiGenerateService generateService;
    private final AiAuditService auditService;
    private final GatewayHeaderValidator gatewayHeaders;

    public AiController(AiGenerateService generateService,
                        AiAuditService auditService,
                        @Value("${security.internal-token}") String internalToken) {
        this.generateService = generateService;
        this.auditService = auditService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @PostMapping("/generate-description")
    public Result<GenerateDescriptionResponse> generateDescription(@Valid @RequestBody GenerateDescriptionRequest request,
                                                                   @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
                                                                   @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken) {
        Long trustedUserId = gatewayHeaders.requireUser(userId, internalToken);
        if (trustedUserId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户身份不能为空");
        }
        request.setUserId(trustedUserId);
        return Result.success(generateService.generate(request));
    }

    @PostMapping({"/audit-content", "/audit"})
    public Result<AuditContentResponse> auditContent(@Valid @RequestBody AuditContentRequest request,
                                                     @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
                                                     @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken) {
        Long trustedUserId = gatewayHeaders.requireUser(userId, internalToken);
        if (trustedUserId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户身份不能为空");
        }
        request.setUserId(trustedUserId);
        return Result.success(auditService.audit(request));
    }
}
