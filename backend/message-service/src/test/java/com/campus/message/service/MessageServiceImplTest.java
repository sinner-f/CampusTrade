package com.campus.message.service;

import com.campus.common.exception.BusinessException;
import com.campus.message.entity.Conversation;
import com.campus.message.entity.MessageRecord;
import com.campus.message.mapper.ConversationMapper;
import com.campus.message.mapper.MessageMapper;
import com.campus.message.service.impl.MessageServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MessageServiceImplTest {
    @Test
    void sendTextMessageIncrementsUnreadForReceiverAndUpdatesPreview() {
        ConversationMapper conversationMapper = mock(ConversationMapper.class);
        MessageMapper messageMapper = mock(MessageMapper.class);
        when(conversationMapper.selectById(7L)).thenReturn(conversation());
        when(messageMapper.insert(any(MessageRecord.class))).thenAnswer(invocation -> {
            invocation.getArgument(0, MessageRecord.class).setId(42L);
            return 1;
        });
        MessageService service = new MessageServiceImpl(conversationMapper, messageMapper);

        service.send(7L, 18L, "下午三点图书馆南门见");

        ArgumentCaptor<MessageRecord> messageCaptor = ArgumentCaptor.forClass(MessageRecord.class);
        verify(messageMapper).insert(messageCaptor.capture());
        assertThat(messageCaptor.getValue().getReceiverId()).isEqualTo(99L);
        ArgumentCaptor<Conversation> conversationCaptor = ArgumentCaptor.forClass(Conversation.class);
        verify(conversationMapper).updateById(conversationCaptor.capture());
        assertThat(conversationCaptor.getValue().getSellerUnread()).isEqualTo(1);
        assertThat(conversationCaptor.getValue().getLastMsgPreview()).isEqualTo("下午三点图书馆南门见");
    }

    @Test
    void nonParticipantCannotReadMessages() {
        ConversationMapper conversationMapper = mock(ConversationMapper.class);
        when(conversationMapper.selectById(7L)).thenReturn(conversation());
        MessageService service = new MessageServiceImpl(conversationMapper, mock(MessageMapper.class));

        assertThatThrownBy(() -> service.listMessages(7L, 55L, 1, 20))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("参与者");
    }

    @Test
    void markReadResetsCurrentUsersUnreadCounter() {
        ConversationMapper conversationMapper = mock(ConversationMapper.class);
        MessageMapper messageMapper = mock(MessageMapper.class);
        when(conversationMapper.selectById(7L)).thenReturn(conversation());
        MessageService service = new MessageServiceImpl(conversationMapper, messageMapper);

        service.markRead(7L, 99L);

        verify(messageMapper).markConversationRead(7L, 99L);
        ArgumentCaptor<Conversation> conversationCaptor = ArgumentCaptor.forClass(Conversation.class);
        verify(conversationMapper).updateById(conversationCaptor.capture());
        assertThat(conversationCaptor.getValue().getSellerUnread()).isZero();
    }

    private Conversation conversation() {
        Conversation conversation = new Conversation();
        conversation.setId(7L);
        conversation.setProductId(88L);
        conversation.setBuyerId(18L);
        conversation.setSellerId(99L);
        conversation.setBuyerUnread(0);
        conversation.setSellerUnread(0);
        conversation.setStatus("NORMAL");
        return conversation;
    }
}
