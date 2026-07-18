package com.campus.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("conversation")
public class Conversation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long buyerId;
    private Long sellerId;
    private Integer contactRound;
    private String status;
    private Long lastMessageId;
    private String lastMsgPreview;
    private LocalDateTime lastMsgAt;
    private Integer buyerUnread;
    private Integer sellerUnread;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime closedAt;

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
    public Long getLastMessageId() { return lastMessageId; }
    public void setLastMessageId(Long lastMessageId) { this.lastMessageId = lastMessageId; }
    public String getLastMsgPreview() { return lastMsgPreview; }
    public void setLastMsgPreview(String lastMsgPreview) { this.lastMsgPreview = lastMsgPreview; }
    public LocalDateTime getLastMsgAt() { return lastMsgAt; }
    public void setLastMsgAt(LocalDateTime lastMsgAt) { this.lastMsgAt = lastMsgAt; }
    public Integer getBuyerUnread() { return buyerUnread; }
    public void setBuyerUnread(Integer buyerUnread) { this.buyerUnread = buyerUnread; }
    public Integer getSellerUnread() { return sellerUnread; }
    public void setSellerUnread(Integer sellerUnread) { this.sellerUnread = sellerUnread; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
}
