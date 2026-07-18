package com.campus.admin.service;

import com.campus.admin.dto.ProductSummaryResponse;
import com.campus.common.result.PageResult;

public interface AdminProductService {
    PageResult<ProductSummaryResponse> list(String status, String keyword, long page, long size);
    void approve(Long adminId, Long productId);
    void reject(Long adminId, Long productId, String reason);
    void offShelf(Long adminId, Long productId, String reason);
}
