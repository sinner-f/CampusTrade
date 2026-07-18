package com.campus.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.message.dto.MessageResponse;
import com.campus.message.entity.Conversation;
import com.campus.message.entity.MessageRecord;
import com.campus.message.mapper.ConversationMapper;
import com.campus.message.mapper.MessageMapper;
import com.campus.message.service.MessageService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MessageServiceImpl implements MessageService {
    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;

    public MessageServiceImpl(ConversationMapper conversationMapper, MessageMapper messageMapper) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
    }

    @Override
    public PageResult<MessageResponse> listMessages(Long conversationId, Long userId, long page, long size) {
        Conversation conversation = requireParticipant(conversationId, userId);
        long safePage = Math.max(1, page);
        long safeSize = Math.min(100, Math.max(1, size));
        Page<MessageRecord> messagePage = messageMapper.selectPage(
            Page.of(safePage, safeSize),
            new LambdaQueryWrapper<MessageRecord>()
                .eq(MessageRecord::getConversationId, conversation.getId())
                .orderByAsc(MessageRecord::getCreatedAt)
        );
        return PageResult.of(
            messagePage.getRecords().stream().map(this::toResponse).toList(),
            messagePage.getCurrent(),
            messagePage.getSize(),
            messagePage.getTotal()
        );
    }

    @Override
    @Transactional
    public MessageResponse send(Long conversationId, Long senderId, String content) {
        Conversation conversation = requireParticipant(conversationId, senderId);
        String text = normalizeContent(content);
        Long receiverId = senderId.equals(conversation.getBuyerId()) ? conversation.getSellerId() : conversation.getBuyerId();
        LocalDateTime now = LocalDateTime.now();
        MessageRecord message = new MessageRecord();
        message.setConversationId(conversation.getId());
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(text);
        message.setMessageType("TEXT");
        message.setIsRead(false);
        message.setCreatedAt(now);
        messageMapper.insert(message);

        conversation.setLastMessageId(message.getId());
        conversation.setLastMsgPreview(text.length() > 120 ? text.substring(0, 120) : text);
        conversation.setLastMsgAt(now);
        conversation.setUpdatedAt(now);
        if (receiverId.equals(conversation.getBuyerId())) {
            conversation.setBuyerUnread((conversation.getBuyerUnread() == null ? 0 : conversation.getBuyerUnread()) + 1);
        } else {
            conversation.setSellerUnread((conversation.getSellerUnread() == null ? 0 : conversation.getSellerUnread()) + 1);
        }
        conversationMapper.updateById(conversation);
        return toResponse(message);
    }

    @Override
    @Transactional
    public void markRead(Long conversationId, Long userId) {
        Conversation conversation = requireParticipant(conversationId, userId);
        messageMapper.markConversationRead(conversation.getId(), userId);
        if (userId.equals(conversation.getBuyerId())) {
            conversation.setBuyerUnread(0);
        } else {
            conversation.setSellerUnread(0);
        }
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationMapper.updateById(conversation);
    }

    private Conversation requireParticipant(Long conversationId, Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !"NORMAL".equals(conversation.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "会话不存在");
        }
        if (!userId.equals(conversation.getBuyerId()) && !userId.equals(conversation.getSellerId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有会话参与者可操作");
        }
        return conversation;
    }

    private String normalizeContent(String content) {
        String text = content == null ? "" : content.trim();
        if (!StringUtils.hasText(text) || text.length() > 500) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "消息内容需为 1-500 个字符");
        }
        return text;
    }

    private MessageResponse toResponse(MessageRecord message) {
        MessageResponse response = new MessageResponse();
        response.setId(message.getId());
        response.setConversationId(message.getConversationId());
        response.setSenderId(message.getSenderId());
        response.setReceiverId(message.getReceiverId());
        response.setContent(message.getContent());
        response.setMessageType(message.getMessageType());
        response.setIsRead(message.getIsRead());
        response.setReadAt(message.getReadAt());
        response.setCreatedAt(message.getCreatedAt());
        return response;
    }
}
