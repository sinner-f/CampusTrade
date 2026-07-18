package com.campus.admin.service.impl;

import com.campus.admin.client.ProductClient;
import com.campus.admin.dto.ProductSummaryResponse;
import com.campus.admin.mapper.AdminOperationLogMapper;
import com.campus.admin.service.AdminProductService;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import static com.campus.admin.service.AdminLogSupport.log;

@Service
public class AdminProductServiceImpl implements AdminProductService {
    private final ProductClient productClient;
    private final AdminOperationLogMapper logMapper;

    public AdminProductServiceImpl(ProductClient productClient, AdminOperationLogMapper logMapper) {
        this.productClient = productClient;
        this.logMapper = logMapper;
    }

    @Override
    public PageResult<ProductSummaryResponse> list(String status, String keyword, long page, long size) {
        return productClient.list(status, keyword, page, size);
    }

    @Override
    public void approve(Long adminId, Long productId) {
        ProductSummaryResponse product = productClient.getProduct(productId);
        if (!"PENDING_REVIEW".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有待审核商品可以通过");
        }
        productClient.updateStatus(productId, "ON_SALE", "管理员审核通过");
        log(logMapper, adminId, "APPROVE_PRODUCT", "PRODUCT", productId, "管理员审核通过");
    }

    @Override
    public void reject(Long adminId, Long productId, String reason) {
        String text = requireReason(reason, "拒绝原因不能为空");
        ProductSummaryResponse product = productClient.getProduct(productId);
        if (!"PENDING_REVIEW".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有待审核商品可以拒绝");
        }
        productClient.updateStatus(productId, "REJECTED", text);
        log(logMapper, adminId, "REJECT_PRODUCT", "PRODUCT", productId, text);
    }

    @Override
    public void offShelf(Long adminId, Long productId, String reason) {
        String text = requireReason(reason, "下架原因不能为空");
        ProductSummaryResponse product = productClient.getProduct(productId);
        if (!"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有在售商品可以下架");
        }
        productClient.updateStatus(productId, "OFF_SHELF", text);
        log(logMapper, adminId, "OFF_SHELF_PRODUCT", "PRODUCT", productId, text);
    }

    private String requireReason(String reason, String message) {
        if (!StringUtils.hasText(reason)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, message);
        }
        return reason.trim();
    }
}
