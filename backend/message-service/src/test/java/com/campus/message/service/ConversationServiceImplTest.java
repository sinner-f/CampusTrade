package com.campus.message.service;

import com.campus.common.exception.BusinessException;
import com.campus.message.client.ProductClient;
import com.campus.message.client.UserClient;
import com.campus.message.dto.ProductSummaryResponse;
import com.campus.message.dto.UserInternalResponse;
import com.campus.message.entity.Conversation;
import com.campus.message.mapper.ConversationMapper;
import com.campus.message.service.impl.ConversationServiceImpl;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConversationServiceImplTest {
    @Test
    void createOrGetRejectsBuyerContactingSelf() {
        ConversationService service = new ConversationServiceImpl(
            mock(ConversationMapper.class),
            userClient("NORMAL", "NORMAL"),
            productClient(18L, "ON_SALE")
        );

        assertThatThrownBy(() -> service.createOrGet(18L, 88L, 18L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("自己");
    }

    @Test
    void createOrGetReusesExistingNormalConversation() {
        ConversationMapper conversationMapper = mock(ConversationMapper.class);
        Conversation existing = conversation(7L, 88L, 18L, 99L);
        when(conversationMapper.selectOne(any())).thenReturn(existing);
        ConversationService service = new ConversationServiceImpl(conversationMapper, userClient("NORMAL", "NORMAL"), productClient(99L, "ON_SALE"));

        Conversation response = service.createOrGet(18L, 88L, 99L);

        assertThat(response.getId()).isEqualTo(7L);
        verify(conversationMapper, never()).insert(any(Conversation.class));
    }

    private Conversation conversation(Long id, Long productId, Long buyerId, Long sellerId) {
        Conversation conversation = new Conversation();
        conversation.setId(id);
        conversation.setProductId(productId);
        conversation.setBuyerId(buyerId);
        conversation.setSellerId(sellerId);
        conversation.setContactRound(1);
        conversation.setStatus("NORMAL");
        return conversation;
    }

    private ProductClient productClient(Long sellerId, String status) {
        ProductClient productClient = mock(ProductClient.class);
        ProductSummaryResponse product = new ProductSummaryResponse();
        product.setId(88L);
        product.setSellerId(sellerId);
        product.setStatus(status);
        when(productClient.getProduct(88L)).thenReturn(product);
        return productClient;
    }

    private UserClient userClient(String buyerStatus, String sellerStatus) {
        UserClient userClient = mock(UserClient.class);
        when(userClient.getUser(18L)).thenReturn(user(18L, buyerStatus));
        when(userClient.getUser(99L)).thenReturn(user(99L, sellerStatus));
        return userClient;
    }

    private UserInternalResponse user(Long id, String status) {
        UserInternalResponse user = new UserInternalResponse();
        user.setId(id);
        user.setStatus(status);
        return user;
    }
}
