package com.campus.message.service;

import com.campus.common.result.PageResult;
import com.campus.message.dto.ConversationResponse;
import com.campus.message.entity.Conversation;

public interface ConversationService {
    Conversation createOrGet(Long buyerId, Long productId, Long sellerId);

    PageResult<ConversationResponse> listConversations(Long userId, long page, long size);
}
