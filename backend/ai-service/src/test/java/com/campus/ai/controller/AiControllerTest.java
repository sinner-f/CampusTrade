package com.campus.ai.controller;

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
    @Test
    void generateDescriptionRejectsMissingUserIdBeforeCallingService() {
        AiGenerateService generateService = mock(AiGenerateService.class);
        AiController controller = new AiController(generateService, mock(AiAuditService.class));
        GenerateDescriptionRequest request = new GenerateDescriptionRequest();
        request.setKeywords("机械键盘 青轴");
        request.setCategoryCode("digital");
        request.setCondition("GOOD");
        request.setPrice(new BigDecimal("99.00"));

        assertThatThrownBy(() -> controller.generateDescription(request, null))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("用户");
        verifyNoInteractions(generateService);
    }
}
