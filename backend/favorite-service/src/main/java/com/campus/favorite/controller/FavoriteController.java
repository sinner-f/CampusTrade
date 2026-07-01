package com.campus.favorite.controller;

import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.favorite.dto.FavoriteResponse;
import com.campus.favorite.service.FavoriteService;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{productId}")
    public Result<Void> add(
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @PathVariable Long productId
    ) {
        favoriteService.addFavorite(userId, productId);
        return Result.success(null);
    }

    @DeleteMapping("/{productId}")
    public Result<Void> remove(
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @PathVariable Long productId
    ) {
        favoriteService.removeFavorite(userId, productId);
        return Result.success(null);
    }

    @GetMapping
    public Result<PageResult<FavoriteResponse>> list(
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size
    ) {
        return Result.success(favoriteService.listFavorites(userId, page, size));
    }

    @GetMapping("/check/{productId}")
    public Result<Map<String, Boolean>> check(
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @PathVariable Long productId
    ) {
        return Result.success(Map.of("isFavorite", favoriteService.isFavorite(userId, productId)));
    }
}
