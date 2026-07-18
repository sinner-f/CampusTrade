package com.campus.product.dto;

import jakarta.validation.constraints.NotNull;

public class OrderCreateRequest {
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    private String remark;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
