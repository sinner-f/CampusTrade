package com.campus.message.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ConversationResponse {
    private Long id;
    private Long productId;
    private Long buyerId;
    private Long sellerId;
    private Integer contactRound;
    private String status;
    private LocalDateTime lastMessageAt;
    private String lastMessage;
    private LocalDateTime createdAt;
    private String productTitle;
    private String productImage;
    private BigDecimal productPrice;
    private PartySummary otherParty;
    private Integer unreadCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public Integer getContactRound() { return contactRound; }
    public void setContactRound(Integer contactRound) { this.contactRound = contactRound; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getLastMessageAt() { return lastMessageAt; }
    public void setLastMessageAt(LocalDateTime lastMessageAt) { this.lastMessageAt = lastMessageAt; }
    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getProductTitle() { return productTitle; }
    public void setProductTitle(String productTitle) { this.productTitle = productTitle; }
    public String getProductImage() { return productImage; }
    public void setProductImage(String productImage) { this.productImage = productImage; }
    public BigDecimal getProductPrice() { return productPrice; }
    public void setProductPrice(BigDecimal productPrice) { this.productPrice = productPrice; }
    public PartySummary getOtherParty() { return otherParty; }
    public void setOtherParty(PartySummary otherParty) { this.otherParty = otherParty; }
    public Integer getUnreadCount() { return unreadCount; }
    public void setUnreadCount(Integer unreadCount) { this.unreadCount = unreadCount; }
}
