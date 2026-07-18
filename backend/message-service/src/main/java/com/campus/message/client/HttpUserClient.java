package com.campus.message.client;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.message.dto.InternalApiResponse;
import com.campus.message.dto.UserInternalResponse;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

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
    public UserInternalResponse getUser(Long userId) {
        try {
            ResponseEntity<InternalApiResponse<UserInternalResponse>> response = restTemplate.exchange(
                baseUrl + "/internal/v1/users/" + userId,
                HttpMethod.GET,
                entity(),
                new ParameterizedTypeReference<InternalApiResponse<UserInternalResponse>>() {}
            );
            InternalApiResponse<UserInternalResponse> body = response.getBody();
            if (body == null || body.getCode() != 200 || body.getData() == null) {
                throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "用户服务不可用");
            }
            return body.getData();
        } catch (BusinessException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "用户服务不可用");
        }
    }

    @Override
    public List<UserInternalResponse> getUsers(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        List<UserInternalResponse> users = new ArrayList<>();
        for (Long userId : new LinkedHashSet<>(userIds)) {
            users.add(getUser(userId));
        }
        return users;
    }

    private HttpEntity<Void> entity() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Token", internalToken);
        return new HttpEntity<>(headers);
    }
}
