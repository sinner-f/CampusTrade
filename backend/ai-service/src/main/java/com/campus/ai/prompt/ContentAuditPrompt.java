package com.campus.ai.prompt;

import com.campus.ai.dto.AuditContentRequest;

public final class ContentAuditPrompt {
    private ContentAuditPrompt() {}

    public static String build(AuditContentRequest request) {
        return """
            你是校园二手交易平台的文本内容审核助手。请审核商品标题和描述是否涉及违法违禁、诈骗、危险品、辱骂或明显风险。
            不要因为模型不确定直接拒绝，无法确定时返回 MANUAL_REVIEW。
            请只返回 JSON：{"result":"PASS|MANUAL_REVIEW|REJECT|ERROR","riskLevel":"LOW|MEDIUM|HIGH|UNKNOWN","reason":"...","suggestion":"..."}
            标题：%s
            内容：%s
            """.formatted(request.getTitle() == null ? "" : request.getTitle(), request.getContent());
    }
}
