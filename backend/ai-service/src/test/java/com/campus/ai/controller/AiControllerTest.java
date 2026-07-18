package com.campus.ai.controller;

import com.campus.ai.dto.AuditContentRequest;
import com.campus.ai.dto.GenerateDescriptionRequest;
import com.campus.ai.service.AiAuditService;
import com.campus.ai.service.AiGenerateService;
import com.campus.common.exception.BusinessException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class AiControllerTest {
    private static final String INTERNAL_TOKEN = "test-internal-token-test-internal-token";

    @Test
    void generateDescriptionRejectsMissingUserIdBeforeCallingService() {
        AiGenerateService generateService = mock(AiGenerateService.class);
        AiController controller = new AiController(generateService, mock(AiAuditService.class), INTERNAL_TOKEN);
        GenerateDescriptionRequest request = new GenerateDescriptionRequest();
        request.setKeywords("keyboard");
        request.setCategoryCode("digital");
        request.setCondition("GOOD");
        request.setPrice(new BigDecimal("99.00"));

        assertThatThrownBy(() -> controller.generateDescription(request, null, INTERNAL_TOKEN))
            .isInstanceOf(BusinessException.class);
        verifyNoInteractions(generateService);
    }

    @Test
    void generateDescriptionDoesNotTrustUserIdFromRequestBodyWithoutGatewayHeader() {
        AiGenerateService generateService = mock(AiGenerateService.class);
        AiController controller = new AiController(generateService, mock(AiAuditService.class), INTERNAL_TOKEN);
        GenerateDescriptionRequest request = new GenerateDescriptionRequest();
        request.setUserId(99L);
        request.setKeywords("keyboard");
        request.setCategoryCode("digital");
        request.setCondition("GOOD");
        request.setPrice(new BigDecimal("99.00"));

        assertThatThrownBy(() -> controller.generateDescription(request, null, null))
            .isInstanceOf(BusinessException.class);
        verifyNoInteractions(generateService);
    }

    @Test
    void auditContentRejectsMissingUserIdBeforeCallingService() {
        AiAuditService auditService = mock(AiAuditService.class);
        AiController controller = new AiController(mock(AiGenerateService.class), auditService, INTERNAL_TOKEN);
        AuditContentRequest request = new AuditContentRequest();
        request.setContent("二手书桌");

        assertThatThrownBy(() -> controller.auditContent(request, null, INTERNAL_TOKEN))
            .isInstanceOf(BusinessException.class);
        verifyNoInteractions(auditService);
    }

    @Test
    void auditContentDoesNotTrustUserIdFromRequestBodyWithoutGatewayHeader() {
        AiAuditService auditService = mock(AiAuditService.class);
        AiController controller = new AiController(mock(AiGenerateService.class), auditService, INTERNAL_TOKEN);
        AuditContentRequest request = new AuditContentRequest();
        request.setUserId(99L);
        request.setContent("二手书桌");

        assertThatThrownBy(() -> controller.auditContent(request, null, null))
            .isInstanceOf(BusinessException.class);
        verifyNoInteractions(auditService);
    }
}
