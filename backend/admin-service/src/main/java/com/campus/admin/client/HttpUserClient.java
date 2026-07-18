package com.campus.admin.client;



import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.admin.dto.InternalApiResponse;
import com.campus.admin.dto.StatusUpdateRequest;
import com.campus.admin.dto.UserSummaryResponse;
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
public class HttpUserClient implements UserClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String internalToken;

    public HttpUserClient(RestTemplate restTemplate,
                          @Value("${services.user.base-url:http://localhost:8102}") String baseUrl,
                          @Value("${security.internal-token}") String internalToken) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @Override
    public PageResult<UserSummaryResponse> list(String keyword, String status, long page, long size) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/internal/v1/users")
            .queryParam("page", page)
            .queryParam("size", size)
            .queryParamIfPresent("keyword", java.util.Optional.ofNullable(keyword))
            .queryParamIfPresent("status", java.util.Optional.ofNullable(status))
            .toUriString();
        return exchange(url, HttpMethod.GET, entity(null),
            new ParameterizedTypeReference<InternalApiResponse<PageResult<UserSummaryResponse>>>() {});
    }

    @Override
    public UserSummaryResponse getUser(Long userId) {
        return exchange(baseUrl + "/internal/v1/users/" + userId, HttpMethod.GET, entity(null),
            new ParameterizedTypeReference<InternalApiResponse<UserSummaryResponse>>() {});
    }

    @Override
    public void updateStatus(Long userId, String status) {
        exchange(baseUrl + "/internal/v1/users/" + userId + "/status", HttpMethod.PUT,
            entity(new StatusUpdateRequest(status, null)),
            new ParameterizedTypeReference<InternalApiResponse<UserSummaryResponse>>() {});
    }

    private <T> T exchange(String url, HttpMethod method, HttpEntity<?> entity, ParameterizedTypeReference<InternalApiResponse<T>> type) {
        try {
            InternalApiResponse<T> body = restTemplate.exchange(url, method, entity, type).getBody();
            if (body == null || body.getCode() != 200) {
                throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "用户服务不可用");
            }
            return body.getData();
        } catch (BusinessException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "用户服务不可用");
        }
    }

    private HttpEntity<?> entity(Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(SecurityConstants.INTERNAL_TOKEN_HEADER, internalToken);
        return new HttpEntity<>(body, headers);
    }
}
