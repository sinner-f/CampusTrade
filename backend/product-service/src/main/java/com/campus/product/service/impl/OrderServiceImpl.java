package com.campus.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.product.client.MessageClient;
import com.campus.product.dto.OrderCreateRequest;
import com.campus.product.dto.OrderResponse;
import com.campus.product.entity.Product;
import com.campus.product.entity.ProductImage;
import com.campus.product.entity.ProductOrder;
import com.campus.product.mapper.ProductImageMapper;
import com.campus.product.mapper.ProductMapper;
import com.campus.product.mapper.ProductOrderMapper;
import com.campus.product.service.OrderService;
import com.campus.product.service.ProductService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {
    private final ProductOrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final ProductImageMapper productImageMapper;
    private final ProductService productService;
    private final MessageClient messageClient;

    public OrderServiceImpl(ProductOrderMapper orderMapper,
                            ProductMapper productMapper,
                            ProductImageMapper productImageMapper,
                            ProductService productService,
                            MessageClient messageClient) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.productImageMapper = productImageMapper;
        this.productService = productService;
        this.messageClient = messageClient;
    }

    @Override
    @Transactional
    public OrderResponse create(OrderCreateRequest request, Long buyerId) {
        requireLogin(buyerId);
        Product product = mustFindProduct(request.getProductId());
        if (!"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该商品当前不可购买");
        }
        if (product.getSellerId().equals(buyerId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不能购买自己的商品");
        }
        boolean exists = orderMapper.exists(new LambdaQueryWrapper<ProductOrder>()
            .eq(ProductOrder::getProductId, product.getId())
            .in(ProductOrder::getStatus, "PENDING", "ACCEPTED"));
        if (exists) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该商品已有进行中的订单");
        }

        ProductOrder order = new ProductOrder();
        order.setProductId(product.getId());
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId());
        order.setPrice(product.getPrice());
        order.setStatus("PENDING");
        order.setRemark(request.getRemark());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException ex) {
            throw new BusinessException(ResultCode.CONFLICT, "该商品已有进行中的订单");
        }
        productService.updateStatus(order.getProductId(), "OFF_SHELF");
        notifySellerOrderCreated(buyerId, product, order);
        return toResponse(order, product);
    }

    private void notifySellerOrderCreated(Long buyerId, Product product, ProductOrder order) {
        String content = "【新订单提醒】买家下单了你的商品「%s」，价格 ¥%s，订单号 %d。请前往「我的订单」查看并处理。"
            .formatted(product.getTitle(), product.getPrice(), order.getId());
        messageClient.sendSystemMessage(buyerId, product.getSellerId(), product.getId(), content);
    }

    @Override
    public PageResult<OrderResponse> list(String role, String status, Long userId, long page, long size) {
        requireLogin(userId);
        if (!"buyer".equals(role) && !"seller".equals(role)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "订单角色不合法");
        }
        long safePage = Math.max(1, page);
        long safeSize = Math.min(50, Math.max(1, size));
        LambdaQueryWrapper<ProductOrder> wrapper = new LambdaQueryWrapper<>();
        if ("seller".equals(role)) {
            wrapper.eq(ProductOrder::getSellerId, userId);
        } else {
            wrapper.eq(ProductOrder::getBuyerId, userId);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(ProductOrder::getStatus, status);
        }
        wrapper.orderByDesc(ProductOrder::getCreatedAt);
        Page<ProductOrder> orderPage = orderMapper.selectPage(Page.of(safePage, safeSize), wrapper);
        List<OrderResponse> records = orderPage.getRecords().stream()
            .map(order -> toResponse(order, findProduct(order.getProductId())))
            .toList();
        return PageResult.of(records, orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
    }

    @Override
    public OrderResponse detail(Long orderId, Long userId) {
        requireLogin(userId);
        ProductOrder order = mustFindOrder(orderId);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权查看该订单");
        }
        return toResponse(order, findProduct(order.getProductId()));
    }

    @Override
    @Transactional
    public void accept(Long orderId, Long sellerId) {
        requireLogin(sellerId);
        ProductOrder order = mustFindOrder(orderId);
        if (!order.getSellerId().equals(sellerId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有卖家可以接受订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只能接受待接单的订单");
        }
        order.setStatus("ACCEPTED");
        order.setAcceptedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        productService.updateStatus(order.getProductId(), "OFF_SHELF");
    }

    @Override
    @Transactional
    public void reject(Long orderId, Long sellerId, String reason) {
        requireLogin(sellerId);
        ProductOrder order = mustFindOrder(orderId);
        if (!order.getSellerId().equals(sellerId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有卖家可以拒绝订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只能拒绝待接单的订单");
        }
        order.setStatus("REJECTED");
        order.setRejectReason(reason);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        productService.updateStatus(order.getProductId(), "ON_SALE");
    }

    @Override
    @Transactional
    public void complete(Long orderId, Long sellerId) {
        requireLogin(sellerId);
        ProductOrder order = mustFindOrder(orderId);
        if (!order.getSellerId().equals(sellerId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有卖家可以确认完成");
        }
        if (!"ACCEPTED".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只能确认已接受的订单");
        }
        order.setStatus("COMPLETED");
        order.setCompletedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        productService.updateStatus(order.getProductId(), "SOLD");
    }

    @Override
    @Transactional
    public void cancel(Long orderId, Long buyerId) {
        requireLogin(buyerId);
        ProductOrder order = mustFindOrder(orderId);
        if (!order.getBuyerId().equals(buyerId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有买家可以取消订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只能取消待接单的订单");
        }
        order.setStatus("CANCELLED");
        order.setCancelledAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        productService.updateStatus(order.getProductId(), "ON_SALE");
    }

    private Product mustFindProduct(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }
        return product;
    }

    private Product findProduct(Long productId) {
        return productMapper.selectById(productId);
    }

    private ProductOrder mustFindOrder(Long orderId) {
        ProductOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "订单不存在");
        }
        return order;
    }

    private void requireLogin(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }

    private OrderResponse toResponse(ProductOrder order, Product product) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setProductId(order.getProductId());
        response.setBuyerId(order.getBuyerId());
        response.setSellerId(order.getSellerId());
        response.setPrice(order.getPrice());
        response.setStatus(order.getStatus());
        response.setRemark(order.getRemark());
        response.setRejectReason(order.getRejectReason());
        response.setCreatedAt(order.getCreatedAt());
        response.setAcceptedAt(order.getAcceptedAt());
        response.setCompletedAt(order.getCompletedAt());
        response.setCancelledAt(order.getCancelledAt());
        if (product != null) {
            response.setProductTitle(product.getTitle());
            List<ProductImage> images = productImageMapper.selectByProductId(product.getId());
            response.setProductCover(images.isEmpty() ? null : images.get(0).getUrl());
        }
        return response;
    }
}
