package com.campus.favorite.client;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.favorite.dto.InternalApiResponse;
import com.campus.favorite.dto.ProductSummaryResponse;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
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
    public ProductSummaryResponse getProduct(Long productId) {
        try {
            ResponseEntity<InternalApiResponse<ProductSummaryResponse>> response = restTemplate.exchange(
                baseUrl + "/internal/v1/products/" + productId,
                HttpMethod.GET,
                entity(),
                new ParameterizedTypeReference<InternalApiResponse<ProductSummaryResponse>>() {}
            );
            InternalApiResponse<ProductSummaryResponse> body = response.getBody();
            if (body == null || body.getCode() != 200 || body.getData() == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
            }
            return body.getData();
        } catch (BusinessException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "商品服务不可用");
        }
    }

    @Override
    public List<ProductSummaryResponse> getProducts(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/internal/v1/products/batch")
            .queryParam("ids", productIds)
            .toUriString();
        try {
            ResponseEntity<InternalApiResponse<List<ProductSummaryResponse>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity(),
                new ParameterizedTypeReference<InternalApiResponse<List<ProductSummaryResponse>>>() {}
            );
            InternalApiResponse<List<ProductSummaryResponse>> body = response.getBody();
            if (body == null || body.getCode() != 200 || body.getData() == null) {
                throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "商品服务不可用");
            }
            return body.getData();
        } catch (BusinessException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "商品服务不可用");
        }
    }

    private HttpEntity<Void> entity() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Token", internalToken);
        return new HttpEntity<>(headers);
    }
}
