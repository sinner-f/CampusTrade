package com.campus.product.client;

import com.campus.common.constant.SecurityConstants;
import com.campus.common.security.SecuritySecretValidator;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class HttpMessageClient implements MessageClient {
    private static final Logger log = LoggerFactory.getLogger(HttpMessageClient.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String internalToken;

    public HttpMessageClient(RestTemplate restTemplate,
                             @Value("${services.message.base-url:http://localhost:8106}") String baseUrl,
                             @Value("${security.internal-token}") String internalToken) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @Override
    public void sendSystemMessage(Long buyerId, Long sellerId, Long productId, String content) {
        try {
            Long conversationId = getOrCreateConversation(buyerId, sellerId, productId);
            if (conversationId == null) {
                log.warn("无法创建会话，跳过消息通知");
                return;
            }
            sendMessage(conversationId, sellerId, content);
        } catch (RestClientException ex) {
            log.warn("发送订单消息通知失败: {}", ex.getMessage());
        }
    }

    private Long getOrCreateConversation(Long buyerId, Long sellerId, Long productId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(SecurityConstants.INTERNAL_TOKEN_HEADER, internalToken);
        headers.set(SecurityConstants.USER_ID_HEADER, String.valueOf(buyerId));
        Map<String, Object> body = Map.of("productId", productId, "sellerId", sellerId);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.exchange(
            baseUrl + "/api/v1/conversations",
            HttpMethod.POST,
            entity,
            Map.class
        );
        Map data = (Map) response.getBody().get("data");
        if (data == null) return null;
        Object id = data.get("id");
        return id instanceof Number ? ((Number) id).longValue() : null;
    }

    private void sendMessage(Long conversationId, Long senderId, String content) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(SecurityConstants.INTERNAL_TOKEN_HEADER, internalToken);
        headers.set(SecurityConstants.USER_ID_HEADER, String.valueOf(senderId));
        Map<String, String> body = Map.of("content", content);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);
        restTemplate.exchange(
            baseUrl + "/api/v1/conversations/" + conversationId + "/messages",
            HttpMethod.POST,
            entity,
            Map.class
        );
    }
}
