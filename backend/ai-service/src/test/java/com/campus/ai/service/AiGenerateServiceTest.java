package com.campus.ai.service;

import com.campus.ai.dto.GenerateDescriptionRequest;
import com.campus.ai.dto.GenerateDescriptionResponse;
import com.campus.ai.entity.AiGenerateLog;
import com.campus.ai.mapper.AiGenerateLogMapper;
import com.campus.ai.properties.DeepSeekProperties;
import com.campus.ai.service.impl.DeepSeekGenerateServiceImpl;
import com.campus.common.exception.BusinessException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class AiGenerateServiceTest {
    @Test
    void fakeModeReturnsStableEditableDraftAndWritesSuccessLog() {
        AiGenerateLogMapper logMapper = mock(AiGenerateLogMapper.class);
        AiGenerateService service = new DeepSeekGenerateServiceImpl(fakeProperties(), null, logMapper);
        GenerateDescriptionRequest request = new GenerateDescriptionRequest();
        request.setUserId(18L);
        request.setKeywords("机械键盘 青轴");
        request.setCategoryCode("digital");
        request.setCondition("GOOD");
        request.setPrice(new BigDecimal("99.00"));

        GenerateDescriptionResponse response = service.generate(request);

        assertThat(response.getTitle()).contains("机械键盘 青轴");
        assertThat(response.getDescription()).contains("校园二手");
        assertThat(response.isFake()).isTrue();
        verify(logMapper).insert(any(AiGenerateLog.class));
    }

    @Test
    void missingUserIdIsRejectedBeforeLogging() {
        AiGenerateLogMapper logMapper = mock(AiGenerateLogMapper.class);
        AiGenerateService service = new DeepSeekGenerateServiceImpl(fakeProperties(), null, logMapper);
        GenerateDescriptionRequest request = new GenerateDescriptionRequest();
        request.setKeywords("机械键盘 青轴");
        request.setCategoryCode("digital");
        request.setCondition("GOOD");
        request.setPrice(new BigDecimal("99.00"));

        assertThatThrownBy(() -> service.generate(request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("用户");
        verifyNoInteractions(logMapper);
    }

    private DeepSeekProperties fakeProperties() {
        DeepSeekProperties properties = new DeepSeekProperties();
        properties.setEnabled(true);
        properties.setFakeMode(true);
        properties.setModel("deepseek-chat");
        return properties;
    }
}
