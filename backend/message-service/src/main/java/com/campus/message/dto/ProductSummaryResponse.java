package com.campus.message.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSummaryResponse {
    private Long id;
    private Long sellerId;
    private String title;
    private BigDecimal price;
    private String status;
    private List<String> images = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
}
