package com.campus.message.mapper;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.message.entity.MessageRecord;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MessageMapper extends BaseMapper<MessageRecord> {
    default void markConversationRead(Long conversationId, Long receiverId) {
        MessageRecord update = new MessageRecord();
        update.setIsRead(true);
        update.setReadAt(LocalDateTime.now());
        update(update, new LambdaUpdateWrapper<MessageRecord>()
            .eq(MessageRecord::getConversationId, conversationId)
            .eq(MessageRecord::getReceiverId, receiverId)
            .eq(MessageRecord::getIsRead, false));
    }
}
