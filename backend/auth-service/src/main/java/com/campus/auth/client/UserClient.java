package com.campus.auth.client;



import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.auth.dto.UserCreateRequest;
import com.campus.auth.dto.UserInternalResponse;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Component
public class UserClient {
    private final RestTemplate restTemplate;
    private final String userBaseUrl;
    private final String internalToken;

    public UserClient(RestTemplate restTemplate,
                      @Value("${services.user.base-url:http://localhost:8102}") String userBaseUrl,
                      @Value("${security.internal-token}") String internalToken) {
        this.restTemplate = restTemplate;
        this.userBaseUrl = userBaseUrl;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    public UserInternalResponse createUser(UserCreateRequest request) {
        ResponseEntity<Result<UserInternalResponse>> response = exchange(
            "/internal/v1/users",
            HttpMethod.POST,
            request,
            new ParameterizedTypeReference<Result<UserInternalResponse>>() {}
        );
        return unwrap(response.getBody());
    }

    public UserInternalResponse getByAccount(String account) {
        ResponseEntity<Result<UserInternalResponse>> response = exchange(
            "/internal/v1/users/by-account?account={account}",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<Result<UserInternalResponse>>() {},
            account
        );
        return unwrap(response.getBody());
    }

    public UserInternalResponse getById(Long userId) {
        ResponseEntity<Result<UserInternalResponse>> response = exchange(
            "/internal/v1/users/{userId}",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<Result<UserInternalResponse>>() {},
            userId
        );
        return unwrap(response.getBody());
    }

    private <T> ResponseEntity<T> exchange(String path, HttpMethod method, Object body,
                                           ParameterizedTypeReference<T> type, Object... uriVariables) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(SecurityConstants.INTERNAL_TOKEN_HEADER, internalToken);
        try {
            return restTemplate.exchange(userBaseUrl + path, method, new HttpEntity<>(body, headers), type, uriVariables);
        } catch (HttpStatusCodeException exception) {
            throw new BusinessException(exception.getStatusCode().value(), "用户服务调用失败");
        }
    }

    private UserInternalResponse unwrap(Result<UserInternalResponse> body) {
        if (body == null) {
            throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "用户服务无响应");
        }
        if (body.getCode() != ResultCode.SUCCESS.getCode()) {
            throw new BusinessException(body.getCode(), body.getMessage());
        }
        return body.getData();
    }
}
