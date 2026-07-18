package com.campus.ai.service;

import com.campus.ai.dto.GenerateDescriptionRequest;
import com.campus.ai.dto.GenerateDescriptionResponse;
import com.campus.ai.entity.AiGenerateLog;
import com.campus.ai.mapper.AiGenerateLogMapper;
import com.campus.ai.properties.DeepSeekProperties;
import com.campus.ai.client.DeepSeekClient;
import com.campus.ai.service.impl.DeepSeekGenerateServiceImpl;
import com.campus.common.exception.BusinessException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AiGenerateServiceTest {
    @Test
    void fakeModeReturnsStableEditableDraftAndWritesSuccessLog() {
        AiGenerateLogMapper logMapper = mock(AiGenerateLogMapper.class);
        AiGenerateService service = new DeepSeekGenerateServiceImpl(fakeProperties(), null, logMapper, new ObjectMapper());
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
        AiGenerateService service = new DeepSeekGenerateServiceImpl(fakeProperties(), null, logMapper, new ObjectMapper());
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

    @Test
    void realModeParsesDeepSeekJsonAndWritesSuccessLog() {
        AiGenerateLogMapper logMapper = mock(AiGenerateLogMapper.class);
        DeepSeekClient client = mock(DeepSeekClient.class);
        when(client.chat(any())).thenReturn("{\"title\":\"校园自取机械键盘\",\"description\":\"青轴机械键盘，适合宿舍学习使用。\"}");
        AiGenerateService service = new DeepSeekGenerateServiceImpl(realProperties(), client, logMapper, new ObjectMapper());

        GenerateDescriptionResponse response = service.generate(validRequest("机械键盘 青轴"));

        assertThat(response.getTitle()).isEqualTo("校园自取机械键盘");
        assertThat(response.getDescription()).contains("青轴机械键盘");
        assertThat(response.isFake()).isFalse();
        verify(logMapper).insert(any(AiGenerateLog.class));
    }

    @Test
    void malformedDeepSeekDraftReturnsFriendlyFailureAndWritesFailureLog() {
        AiGenerateLogMapper logMapper = mock(AiGenerateLogMapper.class);
        DeepSeekClient client = mock(DeepSeekClient.class);
        when(client.chat(any())).thenReturn("不是 JSON");
        AiGenerateService service = new DeepSeekGenerateServiceImpl(realProperties(), client, logMapper, new ObjectMapper());

        assertThatThrownBy(() -> service.generate(validRequest("机械键盘 青轴")))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("AI 生成暂时不可用");
        verify(logMapper).insert(any(AiGenerateLog.class));
    }

    @Test
    void realModeUsesInjectedObjectMapperForParsing() {
        AiGenerateLogMapper logMapper = mock(AiGenerateLogMapper.class);
        DeepSeekClient client = mock(DeepSeekClient.class);
        when(client.chat(any())).thenReturn("{\"title\":\"校园自取机械键盘\",\"description\":\"青轴机械键盘\"}");
        CountingObjectMapper objectMapper = new CountingObjectMapper();
        AiGenerateService service = new DeepSeekGenerateServiceImpl(realProperties(), client, logMapper, objectMapper);

        service.generate(validRequest("机械键盘 青轴"));

        assertThat(objectMapper.readTreeCalls).isEqualTo(1);
    }

    @Test
    void realModeParsesJsonFromMarkdownCodeBlockWithoutTrailingBraceNoise() {
        AiGenerateLogMapper logMapper = mock(AiGenerateLogMapper.class);
        DeepSeekClient client = mock(DeepSeekClient.class);
        when(client.chat(any())).thenReturn("""
            DeepSeek 草稿：
            ```json
            {"title":"校园自取机械键盘","description":"青轴机械键盘"}
            ```
            说明：请忽略这里的 {非 JSON 花括号}
            """);
        AiGenerateService service = new DeepSeekGenerateServiceImpl(realProperties(), client, logMapper, new ObjectMapper());

        GenerateDescriptionResponse response = service.generate(validRequest("机械键盘 青轴"));

        assertThat(response.getTitle()).isEqualTo("校园自取机械键盘");
    }

    @Test
    void generateLogRequestSummaryIsTruncated() {
        AiGenerateLogMapper logMapper = mock(AiGenerateLogMapper.class);
        AiGenerateService service = new DeepSeekGenerateServiceImpl(fakeProperties(), null, logMapper, new ObjectMapper());
        String longKeywords = "机械键盘".repeat(80);

        service.generate(validRequest(longKeywords));

        ArgumentCaptor<AiGenerateLog> captor = ArgumentCaptor.forClass(AiGenerateLog.class);
        verify(logMapper).insert(captor.capture());
        assertThat(captor.getValue().getRequestText()).hasSizeLessThanOrEqualTo(240);
    }

    private GenerateDescriptionRequest validRequest(String keywords) {
        GenerateDescriptionRequest request = new GenerateDescriptionRequest();
        request.setUserId(18L);
        request.setKeywords(keywords);
        request.setCategoryCode("digital");
        request.setCondition("GOOD");
        request.setPrice(new BigDecimal("99.00"));
        return request;
    }

    private DeepSeekProperties fakeProperties() {
        DeepSeekProperties properties = new DeepSeekProperties();
        properties.setEnabled(true);
        properties.setFakeMode(true);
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

    private static class CountingObjectMapper extends ObjectMapper {
        int readTreeCalls;

        @Override
        public JsonNode readTree(String content) throws JsonProcessingException {
            readTreeCalls++;
            return super.readTree(content);
        }
    }
}
