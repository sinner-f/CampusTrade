package com.campus.ai.client;

import com.campus.ai.properties.DeepSeekProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class DeepSeekClient {
    private final DeepSeekProperties properties;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    @Autowired
    public DeepSeekClient(DeepSeekProperties properties, ObjectMapper objectMapper, RestTemplateBuilder builder) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        int timeout = Math.max(1, properties.getTimeoutSeconds());
        this.restTemplate = builder
            .setConnectTimeout(Duration.ofSeconds(timeout))
            .setReadTimeout(Duration.ofSeconds(timeout))
            .build();
    }

    DeepSeekClient(DeepSeekProperties properties, ObjectMapper objectMapper, RestTemplate restTemplate) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplate;
    }

    public String chat(String prompt) {
        if (!StringUtils.hasText(properties.getApiKey())) {
            throw new DeepSeekClientException("DeepSeek API Key 未配置");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(properties.getApiKey());
        Map<String, Object> body = Map.of(
            "model", properties.getModel(),
            "temperature", 0.2,
            "messages", List.of(Map.of("role", "user", "content", prompt))
        );
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                trimTrailingSlash(properties.getBaseUrl()) + "/chat/completions",
                new HttpEntity<>(body, headers),
                String.class
            );
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new DeepSeekClientException("DeepSeek 响应状态异常");
            }
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (!content.isTextual() || !StringUtils.hasText(content.asText())) {
                throw new DeepSeekClientException("DeepSeek 响应内容为空");
            }
            return content.asText();
        } catch (DeepSeekClientException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new DeepSeekClientException("DeepSeek 调用失败");
        } catch (Exception ex) {
            throw new DeepSeekClientException("DeepSeek 响应解析失败");
        }
    }

    private String trimTrailingSlash(String value) {
        if (value == null || value.isBlank()) {
            return "https://api.deepseek.com";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
