package com.campus.product.service;

import com.campus.common.result.PageResult;
import com.campus.product.dto.OrderCreateRequest;
import com.campus.product.dto.OrderResponse;

public interface OrderService {
    OrderResponse create(OrderCreateRequest request, Long buyerId);
    PageResult<OrderResponse> list(String role, String status, Long userId, long page, long size);
    OrderResponse detail(Long orderId, Long userId);
    void accept(Long orderId, Long sellerId);
    void reject(Long orderId, Long sellerId, String reason);
    void complete(Long orderId, Long sellerId);
    void cancel(Long orderId, Long buyerId);
}
