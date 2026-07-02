package com.campus.product.client;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.product.dto.AiAuditRequest;
import com.campus.product.dto.AiAuditResponse;
import com.campus.product.dto.InternalApiResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class HttpAiClient implements AiClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String internalToken;

    public HttpAiClient(RestTemplate restTemplate,
                        @Value("${services.ai.base-url:http://localhost:8105}") String baseUrl,
                        @Value("${security.internal-token}") String internalToken) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @Override
    public AiAuditResponse audit(String title, String description, Long userId, Long targetId) {
        AiAuditRequest request = new AiAuditRequest();
        request.setUserId(userId);
        request.setTargetType("PRODUCT");
        request.setTargetId(targetId);
        request.setTitle(title);
        request.setContent(description);
        try {
            ResponseEntity<InternalApiResponse<AiAuditResponse>> response = restTemplate.exchange(
                baseUrl + "/internal/v1/ai/audit-content",
                HttpMethod.POST,
                entity(request),
                new ParameterizedTypeReference<InternalApiResponse<AiAuditResponse>>() {}
            );
            InternalApiResponse<AiAuditResponse> body = response.getBody();
            if (body == null || body.getCode() != 200 || body.getData() == null) {
                return error("AI 审核服务返回异常");
            }
            return body.getData();
        } catch (RestClientException ex) {
            return error("AI 审核服务暂时不可用");
        }
    }

    private HttpEntity<AiAuditRequest> entity(AiAuditRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Token", internalToken);
        return new HttpEntity<>(request, headers);
    }

    private AiAuditResponse error(String reason) {
        AiAuditResponse response = new AiAuditResponse();
        response.setResult("ERROR");
        response.setRiskLevel("UNKNOWN");
        response.setReason(reason);
        response.setSuggestion("请等待管理员人工审核");
        return response;
    }
}
