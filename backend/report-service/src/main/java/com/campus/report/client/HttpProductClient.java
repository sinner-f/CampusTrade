package com.campus.report.client;



import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.constant.SecurityConstants;
import com.campus.report.dto.InternalApiResponse;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class HttpProductClient implements ProductClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String internalToken;

    public HttpProductClient(RestTemplate restTemplate,
                             @Value("${services.product.base-url:http://localhost:8103}") String baseUrl,
                             @Value("${security.internal-token}") String internalToken) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @Override
    public boolean exists(Long productId) {
        try {
            InternalApiResponse<Map<String, Object>> body = restTemplate.exchange(
                baseUrl + "/internal/v1/products/" + productId,
                HttpMethod.GET,
                entity(),
                new ParameterizedTypeReference<InternalApiResponse<Map<String, Object>>>() {}
            ).getBody();
            return body != null && body.getCode() == 200 && body.getData() != null;
        } catch (RestClientException exception) {
            return false;
        }
    }

    private HttpEntity<Void> entity() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(SecurityConstants.INTERNAL_TOKEN_HEADER, internalToken);
        return new HttpEntity<>(headers);
    }
}
