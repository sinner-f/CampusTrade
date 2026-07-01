package com.campus.message.dto;

public class ConversationCreateRequest {
    private Long productId;
    private Long sellerId;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
}
