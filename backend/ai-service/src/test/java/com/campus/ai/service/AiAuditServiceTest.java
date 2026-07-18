package com.campus.ai.service;

import com.campus.ai.client.DeepSeekClient;
import com.campus.ai.client.DeepSeekClientException;
import com.campus.ai.dto.AuditContentRequest;
import com.campus.ai.dto.AuditContentResponse;
import com.campus.ai.entity.AiAuditLog;
import com.campus.ai.mapper.AiAuditLogMapper;
import com.campus.ai.properties.DeepSeekProperties;
import com.campus.ai.service.impl.DeepSeekAuditServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiAuditServiceTest {
    @Test
    void disabledAiReturnsErrorDecisionAndWritesFailureLog() {
        AiAuditLogMapper logMapper = mock(AiAuditLogMapper.class);
        AiAuditService service = new DeepSeekAuditServiceImpl(disabledProperties(), null, logMapper, new ObjectMapper());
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

    @Test
    void realModeNormalizesDeepSeekAuditJsonAndWritesSuccessLog() {
        AiAuditLogMapper logMapper = mock(AiAuditLogMapper.class);
        DeepSeekClient client = mock(DeepSeekClient.class);
        when(client.chat(any())).thenReturn("""
            {"result":"pass","riskLevel":"low","reason":"内容正常","suggestion":"可发布"}
            """);
        AiAuditService service = new DeepSeekAuditServiceImpl(realProperties(), client, logMapper, new ObjectMapper());

        AuditContentResponse response = service.audit(validRequest("二手书桌，正常使用痕迹"));

        assertThat(response.getResult()).isEqualTo("PASS");
        assertThat(response.getRiskLevel()).isEqualTo("LOW");
        assertThat(response.getReason()).isEqualTo("内容正常");
        verify(logMapper).insert(any(AiAuditLog.class));
    }

    @Test
    void realModeParsesAuditJsonFromMarkdownCodeBlockWithoutTrailingBraceNoise() {
        AiAuditLogMapper logMapper = mock(AiAuditLogMapper.class);
        DeepSeekClient client = mock(DeepSeekClient.class);
        when(client.chat(any())).thenReturn("""
            ```json
            {"result":"PASS","riskLevel":"LOW","reason":"内容正常","suggestion":"可发布"}
            ```
            说明：这里还有 {额外说明}
            """);
        AiAuditService service = new DeepSeekAuditServiceImpl(realProperties(), client, logMapper, new ObjectMapper());

        AuditContentResponse response = service.audit(validRequest("二手书桌，正常使用痕迹"));

        assertThat(response.getResult()).isEqualTo("PASS");
        assertThat(response.getRiskLevel()).isEqualTo("LOW");
    }

    @Test
    void deepSeekFailureFallsBackToErrorDecisionAndWritesFailureLog() {
        AiAuditLogMapper logMapper = mock(AiAuditLogMapper.class);
        DeepSeekClient client = mock(DeepSeekClient.class);
        when(client.chat(any())).thenThrow(new DeepSeekClientException("DeepSeek 调用失败"));
        AiAuditService service = new DeepSeekAuditServiceImpl(realProperties(), client, logMapper, new ObjectMapper());

        AuditContentResponse response = service.audit(validRequest("二手书桌，正常使用痕迹"));

        assertThat(response.getResult()).isEqualTo("ERROR");
        assertThat(response.getRiskLevel()).isEqualTo("UNKNOWN");
        assertThat(response.getReason()).contains("进入人工审核");
        ArgumentCaptor<AiAuditLog> captor = ArgumentCaptor.forClass(AiAuditLog.class);
        verify(logMapper).insert(captor.capture());
        assertThat(captor.getValue().getSuccess()).isFalse();
        assertThat(captor.getValue().getErrorMessage()).doesNotContain("sk-");
    }

    @Test
    void auditLogContentIsTruncated() {
        AiAuditLogMapper logMapper = mock(AiAuditLogMapper.class);
        AiAuditService service = new DeepSeekAuditServiceImpl(disabledProperties(), null, logMapper, new ObjectMapper());

        service.audit(validRequest("二手书桌，正常使用痕迹".repeat(120)));

        ArgumentCaptor<AiAuditLog> captor = ArgumentCaptor.forClass(AiAuditLog.class);
        verify(logMapper).insert(captor.capture());
        assertThat(captor.getValue().getContent()).hasSizeLessThanOrEqualTo(500);
    }

    private AuditContentRequest validRequest(String content) {
        AuditContentRequest request = new AuditContentRequest();
        request.setUserId(18L);
        request.setTargetType("PRODUCT");
        request.setContent(content);
        return request;
    }

    private DeepSeekProperties disabledProperties() {
        DeepSeekProperties properties = new DeepSeekProperties();
        properties.setEnabled(false);
        properties.setFakeMode(false);
        properties.setModel("deepseek-chat");
        return properties;
    }

    private DeepSeekProperties realProperties() {
        DeepSeekProperties properties = new DeepSeekProperties();
        properties.setEnabled(true);
        properties.setFakeMode(false);
        properties.setModel("deepseek-chat");
        return properties;
    }
}
