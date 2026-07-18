package com.campus.product.client;

public interface MessageClient {
    void sendSystemMessage(Long buyerId, Long sellerId, Long productId, String content);
}
