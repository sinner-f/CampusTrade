package com.campus.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.message.client.ProductClient;
import com.campus.message.client.UserClient;
import com.campus.message.dto.ConversationResponse;
import com.campus.message.dto.ProductSummaryResponse;
import com.campus.message.dto.UserInternalResponse;
import com.campus.message.entity.Conversation;
import com.campus.message.mapper.ConversationMapper;
import com.campus.message.service.ConversationService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConversationServiceImpl implements ConversationService {
    private final ConversationMapper conversationMapper;
    private final UserClient userClient;
    private final ProductClient productClient;

    public ConversationServiceImpl(ConversationMapper conversationMapper, UserClient userClient, ProductClient productClient) {
        this.conversationMapper = conversationMapper;
        this.userClient = userClient;
        this.productClient = productClient;
    }

    @Override
    @Transactional
    public Conversation createOrGet(Long buyerId, Long productId, Long sellerId) {
        requireLogin(buyerId);
        if (buyerId.equals(sellerId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "买家不能联系自己");
        }
        ProductSummaryResponse product = productClient.getProduct(productId);
        if (product == null || !"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只能联系在售商品卖家");
        }
        if (!sellerId.equals(product.getSellerId())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "卖家与商品不匹配");
        }
        ensureNormalUser(buyerId, "买家账号状态不可用");
        ensureNormalUser(sellerId, "卖家账号状态不可用");
        Conversation existing = findNormalRound(productId, buyerId, sellerId);
        if (existing != null) {
            return existing;
        }
        Conversation conversation = new Conversation();
        conversation.setProductId(productId);
        conversation.setBuyerId(buyerId);
        conversation.setSellerId(sellerId);
        conversation.setContactRound(1);
        conversation.setStatus("NORMAL");
        conversation.setBuyerUnread(0);
        conversation.setSellerUnread(0);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());
        try {
            conversationMapper.insert(conversation);
            return conversation;
        } catch (DuplicateKeyException ignored) {
            return findNormalRound(productId, buyerId, sellerId);
        }
    }

    @Override
    public PageResult<ConversationResponse> listConversations(Long userId, long page, long size) {
        requireLogin(userId);
        long safePage = Math.max(1, page);
        long safeSize = Math.min(50, Math.max(1, size));
        Page<Conversation> conversationPage = conversationMapper.selectPage(
            Page.of(safePage, safeSize),
            new LambdaQueryWrapper<Conversation>()
                .eq(Conversation::getStatus, "NORMAL")
                .and(wrapper -> wrapper.eq(Conversation::getBuyerId, userId).or().eq(Conversation::getSellerId, userId))
                .orderByDesc(Conversation::getLastMsgAt)
                .orderByDesc(Conversation::getUpdatedAt)
        );
        List<Conversation> records = conversationPage.getRecords();
        Map<Long, ProductSummaryResponse> products = productClient.getProducts(records.stream().map(Conversation::getProductId).toList())
            .stream()
            .collect(Collectors.toMap(ProductSummaryResponse::getId, Function.identity(), (a, b) -> a));
        Map<Long, UserInternalResponse> users = userClient.getUsers(records.stream().map(c -> otherUserId(c, userId)).toList())
            .stream()
            .collect(Collectors.toMap(UserInternalResponse::getId, Function.identity(), (a, b) -> a));
        return PageResult.of(
            records.stream()
                .map(conversation -> ConversationResponseAssembler.toResponse(
                    conversation,
                    userId,
                    products.get(conversation.getProductId()),
                    users.get(otherUserId(conversation, userId))
                ))
                .toList(),
            conversationPage.getCurrent(),
            conversationPage.getSize(),
            conversationPage.getTotal()
        );
    }

    private Long otherUserId(Conversation conversation, Long currentUserId) {
        return currentUserId.equals(conversation.getBuyerId()) ? conversation.getSellerId() : conversation.getBuyerId();
    }

    private void ensureNormalUser(Long userId, String message) {
        UserInternalResponse user = userClient.getUser(userId);
        if (user == null || !"NORMAL".equals(user.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, message);
        }
    }

    private Conversation findNormalRound(Long productId, Long buyerId, Long sellerId) {
        return conversationMapper.selectOne(new LambdaQueryWrapper<Conversation>()
            .eq(Conversation::getProductId, productId)
            .eq(Conversation::getBuyerId, buyerId)
            .eq(Conversation::getSellerId, sellerId)
            .eq(Conversation::getContactRound, 1)
            .eq(Conversation::getStatus, "NORMAL"));
    }

    private void requireLogin(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }
}
