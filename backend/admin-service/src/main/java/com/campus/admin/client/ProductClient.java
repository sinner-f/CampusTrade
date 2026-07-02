package com.campus.admin.client;

import com.campus.common.result.PageResult;
import com.campus.admin.dto.ProductSummaryResponse;

public interface ProductClient {
    PageResult<ProductSummaryResponse> list(String status, String keyword, long page, long size);
    ProductSummaryResponse getProduct(Long productId);
    void updateStatus(Long productId, String status, String reason);
}
