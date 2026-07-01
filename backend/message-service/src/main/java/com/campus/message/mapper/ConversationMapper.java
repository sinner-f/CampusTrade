package com.campus.message.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.message.entity.Conversation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ConversationMapper extends BaseMapper<Conversation> {
    default Conversation selectNormalRound(Long productId, Long buyerId, Long sellerId) {
        return selectOne(new LambdaQueryWrapper<Conversation>()
            .eq(Conversation::getProductId, productId)
            .eq(Conversation::getBuyerId, buyerId)
            .eq(Conversation::getSellerId, sellerId)
            .eq(Conversation::getContactRound, 1)
            .eq(Conversation::getStatus, "NORMAL"));
    }
}
