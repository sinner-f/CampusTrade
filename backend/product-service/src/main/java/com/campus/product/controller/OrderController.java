package com.campus.product.controller;

import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.security.GatewayHeaderValidator;
import com.campus.product.dto.OrderCreateRequest;
import com.campus.product.dto.OrderResponse;
import com.campus.product.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orderService;
    private final GatewayHeaderValidator gatewayHeaders;

    public OrderController(OrderService orderService,
                           @Value("${security.internal-token}") String internalToken) {
        this.orderService = orderService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @PostMapping
    public Result<OrderResponse> create(
        @Valid @RequestBody OrderCreateRequest request,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        return Result.success(orderService.create(request, gatewayHeaders.requireUser(userId, internalToken)));
    }

    @GetMapping
    public Result<PageResult<OrderResponse>> list(
        @RequestParam(defaultValue = "buyer") String role,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        return Result.success(orderService.list(
            role, status,
            gatewayHeaders.requireUser(userId, internalToken),
            page, size
        ));
    }

    @GetMapping("/{orderId}")
    public Result<OrderResponse> detail(
        @PathVariable Long orderId,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        return Result.success(orderService.detail(orderId, gatewayHeaders.requireUser(userId, internalToken)));
    }

    @PutMapping("/{orderId}/accept")
    public Result<Void> accept(
        @PathVariable Long orderId,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        orderService.accept(orderId, gatewayHeaders.requireUser(userId, internalToken));
        return Result.success(null);
    }

    @PutMapping("/{orderId}/reject")
    public Result<Void> reject(
        @PathVariable Long orderId,
        @RequestParam(required = false) String reason,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        orderService.reject(orderId, gatewayHeaders.requireUser(userId, internalToken), reason);
        return Result.success(null);
    }

    @PutMapping("/{orderId}/complete")
    public Result<Void> complete(
        @PathVariable Long orderId,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        orderService.complete(orderId, gatewayHeaders.requireUser(userId, internalToken));
        return Result.success(null);
    }

    @PutMapping("/{orderId}/cancel")
    public Result<Void> cancel(
        @PathVariable Long orderId,
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken
    ) {
        orderService.cancel(orderId, gatewayHeaders.requireUser(userId, internalToken));
        return Result.success(null);
    }
}
