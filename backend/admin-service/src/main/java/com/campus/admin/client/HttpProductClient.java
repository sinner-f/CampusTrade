package com.campus.admin.client;



import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.admin.dto.InternalApiResponse;
import com.campus.admin.dto.ProductSummaryResponse;
import com.campus.admin.dto.StatusUpdateRequest;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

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
    public PageResult<ProductSummaryResponse> list(String status, String keyword, long page, long size) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/api/v1/products")
            .queryParam("page", page)
            .queryParam("size", size)
            .queryParamIfPresent("status", java.util.Optional.ofNullable(status))
            .queryParamIfPresent("keyword", java.util.Optional.ofNullable(keyword))
            .toUriString();
        return exchange(url, HttpMethod.GET, adminEntity(null),
            new ParameterizedTypeReference<InternalApiResponse<PageResult<ProductSummaryResponse>>>() {});
    }

    @Override
    public ProductSummaryResponse getProduct(Long productId) {
        return exchange(baseUrl + "/internal/v1/products/" + productId, HttpMethod.GET, internalEntity(null),
            new ParameterizedTypeReference<InternalApiResponse<ProductSummaryResponse>>() {});
    }

    @Override
    public void updateStatus(Long productId, String status, String reason) {
        exchange(baseUrl + "/internal/v1/products/" + productId + "/status", HttpMethod.PUT,
            internalEntity(new StatusUpdateRequest(status, reason)),
            new ParameterizedTypeReference<InternalApiResponse<Void>>() {});
    }

    private <T> T exchange(String url, HttpMethod method, HttpEntity<?> entity, ParameterizedTypeReference<InternalApiResponse<T>> type) {
        try {
            InternalApiResponse<T> body = restTemplate.exchange(url, method, entity, type).getBody();
            if (body == null || body.getCode() != 200) {
                throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "商品服务不可用");
            }
            return body.getData();
        } catch (BusinessException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "商品服务不可用");
        }
    }

    private HttpEntity<?> internalEntity(Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(SecurityConstants.INTERNAL_TOKEN_HEADER, internalToken);
        return new HttpEntity<>(body, headers);
    }

    private HttpEntity<?> adminEntity(Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(SecurityConstants.USER_ROLE_HEADER, "ADMIN");
        headers.set(SecurityConstants.INTERNAL_TOKEN_HEADER, internalToken);
        return new HttpEntity<>(body, headers);
    }
}
