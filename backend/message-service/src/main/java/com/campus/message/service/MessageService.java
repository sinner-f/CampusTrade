package com.campus.message.service;

import com.campus.common.result.PageResult;
import com.campus.message.dto.MessageResponse;

public interface MessageService {
    PageResult<MessageResponse> listMessages(Long conversationId, Long userId, long page, long size);

    MessageResponse send(Long conversationId, Long senderId, String content);

    void markRead(Long conversationId, Long userId);
}
