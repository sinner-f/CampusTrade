package com.campus.favorite.service;

import com.campus.common.result.PageResult;
import com.campus.favorite.dto.FavoriteResponse;

public interface FavoriteService {
    void addFavorite(Long userId, Long productId);

    void removeFavorite(Long userId, Long productId);

    PageResult<FavoriteResponse> listFavorites(Long userId, long page, long size);

    boolean isFavorite(Long userId, Long productId);
}
