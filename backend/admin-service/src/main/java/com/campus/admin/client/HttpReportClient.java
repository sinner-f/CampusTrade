package com.campus.admin.client;



import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.admin.dto.InternalApiResponse;
import com.campus.admin.dto.ReportStatusUpdateRequest;
import com.campus.admin.dto.ReportSummaryResponse;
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
public class HttpReportClient implements ReportClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String internalToken;

    public HttpReportClient(RestTemplate restTemplate,
                            @Value("${services.report.base-url:http://localhost:8108}") String baseUrl,
                            @Value("${security.internal-token}") String internalToken) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @Override
    public PageResult<ReportSummaryResponse> list(String status, String targetType, long page, long size) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/internal/v1/reports")
            .queryParam("page", page)
            .queryParam("size", size)
            .queryParamIfPresent("status", java.util.Optional.ofNullable(status))
            .queryParamIfPresent("targetType", java.util.Optional.ofNullable(targetType))
            .toUriString();
        return exchange(url, HttpMethod.GET, entity(null),
            new ParameterizedTypeReference<InternalApiResponse<PageResult<ReportSummaryResponse>>>() {});
    }

    @Override
    public ReportSummaryResponse getReport(Long reportId) {
        return exchange(baseUrl + "/internal/v1/reports/" + reportId, HttpMethod.GET, entity(null),
            new ParameterizedTypeReference<InternalApiResponse<ReportSummaryResponse>>() {});
    }

    @Override
    public void updateStatus(Long reportId, Long handlerId, String status, String handleResult) {
        exchange(baseUrl + "/internal/v1/reports/" + reportId + "/status", HttpMethod.PUT,
            entity(new ReportStatusUpdateRequest(status, handleResult, handlerId)),
            new ParameterizedTypeReference<InternalApiResponse<Void>>() {});
    }

    private <T> T exchange(String url, HttpMethod method, HttpEntity<?> entity, ParameterizedTypeReference<InternalApiResponse<T>> type) {
        try {
            InternalApiResponse<T> body = restTemplate.exchange(url, method, entity, type).getBody();
            if (body == null || body.getCode() != 200) {
                throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "举报服务不可用");
            }
            return body.getData();
        } catch (BusinessException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "举报服务不可用");
        }
    }

    private HttpEntity<?> entity(Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(SecurityConstants.INTERNAL_TOKEN_HEADER, internalToken);
        return new HttpEntity<>(body, headers);
    }
}
