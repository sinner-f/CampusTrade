package com.campus.ai.service.impl;

import com.campus.ai.client.DeepSeekClient;
import com.campus.ai.client.DeepSeekClientException;
import com.campus.ai.dto.AuditContentRequest;
import com.campus.ai.dto.AuditContentResponse;
import com.campus.ai.entity.AiAuditLog;
import com.campus.ai.mapper.AiAuditLogMapper;
import com.campus.ai.prompt.ContentAuditPrompt;
import com.campus.ai.properties.DeepSeekProperties;
import com.campus.ai.service.AiAuditService;
import com.campus.ai.util.ModelJsonExtractor;
import com.campus.common.audit.ContentRiskCheckResult;
import com.campus.common.audit.ContentRiskChecker;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DeepSeekAuditServiceImpl implements AiAuditService {
    private static final Set<String> RESULTS = Set.of("PASS", "MANUAL_REVIEW", "REJECT", "ERROR");
    private static final Set<String> RISK_LEVELS = Set.of("LOW", "MEDIUM", "HIGH", "UNKNOWN");

    private final DeepSeekProperties properties;
    private final DeepSeekClient client;
    private final AiAuditLogMapper logMapper;
    private final ObjectMapper objectMapper;

    public DeepSeekAuditServiceImpl(DeepSeekProperties properties,
                                    DeepSeekClient client,
                                    AiAuditLogMapper logMapper,
                                    ObjectMapper objectMapper) {
        this.properties = properties;
        this.client = client;
        this.logMapper = logMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public AuditContentResponse audit(AuditContentRequest request) {
        String content = buildContent(request);
        AuditContentResponse localRisk = localRisk(content);
        if (localRisk != null) {
            insertLog(request, content, localRisk, true, null);
            return localRisk;
        }
        if (!properties.isEnabled()) {
            AuditContentResponse response = new AuditContentResponse("ERROR", "UNKNOWN", "AI 审核未启用，进入人工审核", "请等待管理员审核");
            insertLog(request, content, response, false, "AI 审核未启用");
            return response;
        }
        if (properties.isFakeMode()) {
            AuditContentResponse response = new AuditContentResponse("PASS", "LOW", "fake mode 审核通过", "可正常发布");
            insertLog(request, content, response, true, null);
            return response;
        }
        try {
            AuditContentResponse response = parseAudit(client.chat(ContentAuditPrompt.build(request)));
            insertLog(request, content, response, true, null);
            return response;
        } catch (DeepSeekClientException ex) {
            AuditContentResponse response = new AuditContentResponse("ERROR", "UNKNOWN", "AI 审核暂时不可用，进入人工审核", "请等待管理员审核");
            insertLog(request, content, response, false, ex.getMessage());
            return response;
        }
    }

    private String buildContent(AuditContentRequest request) {
        if (request == null || !StringUtils.hasText(request.getContent())) {
            return "";
        }
        String title = request.getTitle() == null ? "" : request.getTitle();
        return (title + "\n" + request.getContent()).trim();
    }

    private AuditContentResponse localRisk(String content) {
        ContentRiskCheckResult result = ContentRiskChecker.check(content);
        if (result.hasRisk()) {
            return new AuditContentResponse("MANUAL_REVIEW", "MEDIUM", "命中本地风险词：" + result.word(), "请人工复核商品内容");
        }
        return null;
    }

    private AuditContentResponse parseAudit(String text) {
        try {
            JsonNode node = objectMapper.readTree(extractJson(text));
            String result = normalize(node.path("result").asText(), RESULTS, "ERROR");
            String riskLevel = normalize(node.path("riskLevel").asText(), RISK_LEVELS, "UNKNOWN");
            String reason = node.path("reason").asText("AI 审核完成");
            String suggestion = node.path("suggestion").asText("");
            return new AuditContentResponse(result, riskLevel, reason, suggestion);
        } catch (Exception ex) {
            throw new DeepSeekClientException("DeepSeek 审核结果不是可解析 JSON");
        }
    }

    private String normalize(String value, Set<String> allowed, String fallback) {
        String upper = value == null ? "" : value.trim().toUpperCase();
        return allowed.contains(upper) ? upper : fallback;
    }

    private String extractJson(String text) {
        return ModelJsonExtractor.extract(text, "DeepSeek 审核结果不是 JSON");
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, Math.max(0, maxLength - 3)) + "...";
    }

    private void insertLog(AuditContentRequest request, String content, AuditContentResponse response, boolean success, String error) {
        AiAuditLog log = new AiAuditLog();
        log.setUserId(request == null ? null : request.getUserId());
        log.setTargetType(request == null ? null : request.getTargetType());
        log.setTargetId(request == null ? null : request.getTargetId());
        log.setContent(truncate(content, 500));
        log.setResult(response.getResult());
        log.setRiskLevel(response.getRiskLevel());
        log.setReason(response.getReason());
        log.setModelName(properties.getModel());
        log.setSuccess(success);
        log.setErrorMessage(error);
        log.setCreatedAt(LocalDateTime.now());
        logMapper.insert(log);
    }
}
