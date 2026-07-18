package com.campus.favorite.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.favorite.client.ProductClient;
import com.campus.favorite.client.UserClient;
import com.campus.favorite.dto.FavoriteProductSummary;
import com.campus.favorite.dto.FavoriteResponse;
import com.campus.favorite.dto.ProductSummaryResponse;
import com.campus.favorite.dto.UserInternalResponse;
import com.campus.favorite.entity.Favorite;
import com.campus.favorite.mapper.FavoriteMapper;
import com.campus.favorite.service.FavoriteService;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteMapper favoriteMapper;
    private final UserClient userClient;
    private final ProductClient productClient;

    public FavoriteServiceImpl(FavoriteMapper favoriteMapper, UserClient userClient, ProductClient productClient) {
        this.favoriteMapper = favoriteMapper;
        this.userClient = userClient;
        this.productClient = productClient;
    }

    @Override
    @Transactional
    public void addFavorite(Long userId, Long productId) {
        requireLogin(userId);
        ensureNormalUser(userId);
        ProductSummaryResponse product = productClient.getProduct(productId);
        if (product == null || !"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只能收藏在售商品");
        }
        if (findFavorite(userId, productId) != null) {
            return;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favorite.setCreatedAt(LocalDateTime.now());
        try {
            favoriteMapper.insert(favorite);
        } catch (DuplicateKeyException ignored) {
            // Concurrent duplicate favorite requests are idempotent.
        }
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, Long productId) {
        requireLogin(userId);
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
            .eq(Favorite::getUserId, userId)
            .eq(Favorite::getProductId, productId));
    }

    @Override
    public PageResult<FavoriteResponse> listFavorites(Long userId, long page, long size) {
        requireLogin(userId);
        long safePage = Math.max(1, page);
        long safeSize = Math.min(50, Math.max(1, size));
        Page<Favorite> favoritePage = favoriteMapper.selectPage(
            Page.of(safePage, safeSize),
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreatedAt)
        );
        Map<Long, ProductSummaryResponse> products = productClient.getProducts(
                favoritePage.getRecords().stream().map(Favorite::getProductId).toList()
            )
            .stream()
            .collect(Collectors.toMap(ProductSummaryResponse::getId, Function.identity(), (a, b) -> a));
        return PageResult.of(
            favoritePage.getRecords().stream().map(favorite -> toResponse(favorite, products.get(favorite.getProductId()))).toList(),
            favoritePage.getCurrent(),
            favoritePage.getSize(),
            favoritePage.getTotal()
        );
    }

    @Override
    public boolean isFavorite(Long userId, Long productId) {
        if (userId == null || productId == null) {
            return false;
        }
        return findFavorite(userId, productId) != null;
    }

    private void ensureNormalUser(Long userId) {
        UserInternalResponse user = userClient.getUser(userId);
        if (user == null || !"NORMAL".equals(user.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号状态不可收藏商品");
        }
    }

    private void requireLogin(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }

    private Favorite findFavorite(Long userId, Long productId) {
        return favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
            .eq(Favorite::getUserId, userId)
            .eq(Favorite::getProductId, productId));
    }

    private FavoriteResponse toResponse(Favorite favorite, ProductSummaryResponse product) {
        FavoriteResponse response = new FavoriteResponse();
        response.setId(favorite.getId());
        response.setUserId(favorite.getUserId());
        response.setProductId(favorite.getProductId());
        response.setCreatedAt(favorite.getCreatedAt());
        if (product != null) {
            FavoriteProductSummary summary = new FavoriteProductSummary();
            summary.setId(product.getId());
            summary.setTitle(product.getTitle());
            summary.setPrice(product.getPrice());
            summary.setStatus(product.getStatus());
            summary.setImageUrl(product.getImages() == null || product.getImages().isEmpty() ? null : product.getImages().get(0));
            response.setProduct(summary);
        }
        return response;
    }
}
