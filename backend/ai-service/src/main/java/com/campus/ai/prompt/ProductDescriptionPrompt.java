package com.campus.ai.prompt;

import com.campus.ai.dto.GenerateDescriptionRequest;

public final class ProductDescriptionPrompt {
    private ProductDescriptionPrompt() {}

    public static String build(GenerateDescriptionRequest request) {
        return """
            你是校园二手交易平台的商品文案助手。请根据输入生成真实、简洁、礼貌的商品标题和描述。
            不要编造保修、发票、维修记录、配件或卖家没有提供的信息。
            请只返回 JSON：{"title":"...","description":"..."}
            关键词：%s
            分类：%s
            成色：%s
            价格：%s
            """.formatted(request.getKeywords(), request.getCategoryCode(), request.getCondition(), request.getPrice());
    }
}
