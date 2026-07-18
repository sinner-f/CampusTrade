package com.campus.favorite.dto;

import java.time.LocalDateTime;

public class FavoriteResponse {
    private Long id;
    private Long userId;
    private Long productId;
    private LocalDateTime createdAt;
    private FavoriteProductSummary product;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public FavoriteProductSummary getProduct() { return product; }
    public void setProduct(FavoriteProductSummary product) { this.product = product; }
}
