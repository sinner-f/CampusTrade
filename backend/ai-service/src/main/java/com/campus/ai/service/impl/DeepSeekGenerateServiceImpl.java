package com.campus.ai.service.impl;

import com.campus.ai.client.DeepSeekClient;
import com.campus.ai.client.DeepSeekClientException;
import com.campus.ai.dto.GenerateDescriptionRequest;
import com.campus.ai.dto.GenerateDescriptionResponse;
import com.campus.ai.entity.AiGenerateLog;
import com.campus.ai.mapper.AiGenerateLogMapper;
import com.campus.ai.prompt.ProductDescriptionPrompt;
import com.campus.ai.properties.DeepSeekProperties;
import com.campus.ai.service.AiGenerateService;
import com.campus.ai.util.ModelJsonExtractor;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DeepSeekGenerateServiceImpl implements AiGenerateService {
    private final DeepSeekProperties properties;
    private final DeepSeekClient client;
    private final AiGenerateLogMapper logMapper;
    private final ObjectMapper objectMapper;

    public DeepSeekGenerateServiceImpl(DeepSeekProperties properties,
                                       DeepSeekClient client,
                                       AiGenerateLogMapper logMapper,
                                       ObjectMapper objectMapper) {
        this.properties = properties;
        this.client = client;
        this.logMapper = logMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public GenerateDescriptionResponse generate(GenerateDescriptionRequest request) {
        validate(request);
        String requestText = summary(request);
        if (!properties.isEnabled()) {
            insertLog(request.getUserId(), requestText, null, null, false, "AI 生成未启用");
            throw new BusinessException(ResultCode.BAD_REQUEST, "AI 生成未启用，请手动填写商品信息");
        }
        if (properties.isFakeMode()) {
            GenerateDescriptionResponse response = fakeDraft(request);
            insertLog(request.getUserId(), requestText, response.getTitle(), response.getDescription(), true, null);
            return response;
        }
        try {
            GenerateDescriptionResponse response = parseDraft(client.chat(ProductDescriptionPrompt.build(request)));
            insertLog(request.getUserId(), requestText, response.getTitle(), response.getDescription(), true, null);
            return response;
        } catch (DeepSeekClientException ex) {
            insertLog(request.getUserId(), requestText, null, null, false, ex.getMessage());
            throw new BusinessException(ResultCode.EXTERNAL_SERVICE_ERROR, "AI 生成暂时不可用，请稍后重试或手动填写");
        }
    }

    private void validate(GenerateDescriptionRequest request) {
        if (request == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "生成参数不完整");
        }
        if (request.getUserId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户身份不能为空");
        }
        if (!StringUtils.hasText(request.getKeywords()) || !StringUtils.hasText(request.getCategoryCode())
            || !StringUtils.hasText(request.getCondition()) || request.getPrice() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "生成参数不完整");
        }
    }

    private GenerateDescriptionResponse fakeDraft(GenerateDescriptionRequest request) {
        String keywords = request.getKeywords().trim();
        String title = keywords.length() > 50 ? keywords.substring(0, 50) : keywords;
        return new GenerateDescriptionResponse(
            title + " 校园自取",
            "这是一份校园二手交易草稿：%s。成色为 %s，标价 %s 元。描述可继续编辑，请按实际情况补充使用痕迹、配件和交易地点。"
                .formatted(keywords, request.getCondition(), request.getPrice()),
            true
        );
    }

    private GenerateDescriptionResponse parseDraft(String text) {
        try {
            JsonNode node = objectMapper.readTree(extractJson(text));
            String title = node.path("title").asText();
            String description = node.path("description").asText();
            if (!StringUtils.hasText(title) || !StringUtils.hasText(description)) {
                throw new DeepSeekClientException("DeepSeek 生成结果缺少标题或描述");
            }
            return new GenerateDescriptionResponse(title, description, false);
        } catch (DeepSeekClientException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new DeepSeekClientException("DeepSeek 生成结果不是可解析 JSON");
        }
    }

    private String extractJson(String text) {
        return ModelJsonExtractor.extract(text, "DeepSeek 生成结果不是 JSON");
    }

    private String summary(GenerateDescriptionRequest request) {
        return truncate("keywords=%s, category=%s, condition=%s, price=%s"
            .formatted(request.getKeywords(), request.getCategoryCode(), request.getCondition(), request.getPrice()), 240);
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, Math.max(0, maxLength - 3)) + "...";
    }

    private void insertLog(Long userId, String requestText, String title, String description, boolean success, String error) {
        AiGenerateLog log = new AiGenerateLog();
        log.setUserId(userId);
        log.setRequestText(requestText);
        log.setGeneratedTitle(title);
        log.setGeneratedDescription(description);
        log.setModelName(properties.getModel());
        log.setSuccess(success);
        log.setErrorMessage(error);
        log.setCreatedAt(LocalDateTime.now());
        logMapper.insert(log);
    }
}
