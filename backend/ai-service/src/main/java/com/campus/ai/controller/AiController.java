package com.campus.ai.controller;

import com.campus.ai.dto.AuditContentRequest;
import com.campus.ai.dto.AuditContentResponse;
import com.campus.ai.dto.GenerateDescriptionRequest;
import com.campus.ai.dto.GenerateDescriptionResponse;
import com.campus.ai.service.AiAuditService;
import com.campus.ai.service.AiGenerateService;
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
@RequestMapping("/api/v1/ai")
public class AiController {
    private final AiGenerateService generateService;
    private final AiAuditService auditService;

    public AiController(AiGenerateService generateService, AiAuditService auditService) {
        this.generateService = generateService;
        this.auditService = auditService;
    }

    @PostMapping("/generate-description")
    public Result<GenerateDescriptionResponse> generateDescription(@Valid @RequestBody GenerateDescriptionRequest request,
                                                                   @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (request.getUserId() == null) {
            request.setUserId(userId);
        }
        if (request.getUserId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户身份不能为空");
        }
        return Result.success(generateService.generate(request));
    }

    @PostMapping({"/audit-content", "/audit"})
    public Result<AuditContentResponse> auditContent(@Valid @RequestBody AuditContentRequest request,
                                                     @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (request.getUserId() == null) {
            request.setUserId(userId);
        }
        return Result.success(auditService.audit(request));
    }
}
