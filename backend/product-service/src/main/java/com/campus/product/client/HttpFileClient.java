package com.campus.product.client;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.product.dto.FileInfoResponse;
import com.campus.product.dto.InternalApiResponse;
import java.net.URI;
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
public class HttpFileClient implements FileClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String internalToken;

    public HttpFileClient(RestTemplate restTemplate,
                          @Value("${services.file.base-url:http://localhost:8104}") String baseUrl,
                          @Value("${security.internal-token}") String internalToken) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @Override
    public FileInfoResponse getInfo(String url) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl + "/internal/v1/files/info")
                .queryParam("url", url)
                .build()
                .toUri();
            ResponseEntity<InternalApiResponse<FileInfoResponse>> response = restTemplate.exchange(
                uri,
                HttpMethod.GET,
                entity(),
                new ParameterizedTypeReference<InternalApiResponse<FileInfoResponse>>() {}
            );
            InternalApiResponse<FileInfoResponse> body = response.getBody();
            if (body == null || body.getCode() != 200 || body.getData() == null) {
                throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "文件服务不可用");
            }
            return body.getData();
        } catch (BusinessException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "文件服务不可用");
        }
    }

    private HttpEntity<Void> entity() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Token", internalToken);
        return new HttpEntity<>(headers);
    }
}
