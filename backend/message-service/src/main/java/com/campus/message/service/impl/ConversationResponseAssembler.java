package com.campus.message.service.impl;

import com.campus.message.dto.ConversationResponse;
import com.campus.message.dto.PartySummary;
import com.campus.message.dto.ProductSummaryResponse;
import com.campus.message.dto.UserInternalResponse;
import com.campus.message.entity.Conversation;

public final class ConversationResponseAssembler {
    private ConversationResponseAssembler() {
    }

    public static ConversationResponse toResponse(
        Conversation conversation,
        Long currentUserId,
        ProductSummaryResponse product,
        UserInternalResponse otherUser
    ) {
        ConversationResponse response = new ConversationResponse();
        response.setId(conversation.getId());
        response.setProductId(conversation.getProductId());
        response.setBuyerId(conversation.getBuyerId());
        response.setSellerId(conversation.getSellerId());
        response.setContactRound(conversation.getContactRound());
        response.setStatus(conversation.getStatus());
        response.setLastMessageAt(conversation.getLastMsgAt());
        response.setLastMessage(conversation.getLastMsgPreview());
        response.setCreatedAt(conversation.getCreatedAt());
        response.setUnreadCount(currentUserId.equals(conversation.getBuyerId()) ? conversation.getBuyerUnread() : conversation.getSellerUnread());
        if (product != null) {
            response.setProductTitle(product.getTitle());
            response.setProductPrice(product.getPrice());
            response.setProductImage(product.getImages() == null || product.getImages().isEmpty() ? null : product.getImages().get(0));
        }
        if (otherUser != null) {
            PartySummary summary = new PartySummary();
            summary.setId(otherUser.getId());
            summary.setNickname(otherUser.getNickname());
            summary.setAvatar(otherUser.getAvatar());
            response.setOtherParty(summary);
        }
        return response;
    }
}
