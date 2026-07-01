package com.campus.ai.service;

import com.campus.ai.dto.AuditContentRequest;
import com.campus.ai.dto.AuditContentResponse;
import com.campus.ai.entity.AiAuditLog;
import com.campus.ai.mapper.AiAuditLogMapper;
import com.campus.ai.properties.DeepSeekProperties;
import com.campus.ai.service.impl.DeepSeekAuditServiceImpl;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AiAuditServiceTest {
    @Test
    void disabledAiReturnsErrorDecisionAndWritesFailureLog() {
        AiAuditLogMapper logMapper = mock(AiAuditLogMapper.class);
        AiAuditService service = new DeepSeekAuditServiceImpl(disabledProperties(), null, logMapper);
        AuditContentRequest request = new AuditContentRequest();
        request.setUserId(18L);
        request.setTargetType("PRODUCT");
        request.setContent("二手书桌，正常使用痕迹");

        AuditContentResponse response = service.audit(request);

        assertThat(response.getResult()).isEqualTo("ERROR");
        assertThat(response.getRiskLevel()).isEqualTo("UNKNOWN");
        assertThat(response.getReason()).contains("AI 审核未启用");
        verify(logMapper).insert(any(AiAuditLog.class));
    }

    private DeepSeekProperties disabledProperties() {
        DeepSeekProperties properties = new DeepSeekProperties();
        properties.setEnabled(false);
        properties.setFakeMode(false);
        properties.setModel("deepseek-chat");
        return properties;
    }
}
