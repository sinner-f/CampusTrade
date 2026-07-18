package com.campus.favorite.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.security.GatewayHeaderValidator;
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
    private final GatewayHeaderValidator gatewayHeaders;

    public FavoriteController(FavoriteService favoriteService,
                              @Value("${security.internal-token}") String internalToken) {
        this.favoriteService = favoriteService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @PostMapping("/{productId}")
    public Result<Void> add(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable Long productId
    ) {
        favoriteService.addFavorite(gatewayHeaders.requireUser(userId, internalToken), productId);
        return Result.success(null);
    }

    @DeleteMapping("/{productId}")
    public Result<Void> remove(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable Long productId
    ) {
        favoriteService.removeFavorite(gatewayHeaders.requireUser(userId, internalToken), productId);
        return Result.success(null);
    }

    @GetMapping
    public Result<PageResult<FavoriteResponse>> list(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size
    ) {
        return Result.success(favoriteService.listFavorites(gatewayHeaders.requireUser(userId, internalToken), page, size));
    }

    @GetMapping("/check/{productId}")
    public Result<Map<String, Boolean>> check(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable Long productId
    ) {
        return Result.success(Map.of("isFavorite", favoriteService.isFavorite(gatewayHeaders.requireUser(userId, internalToken), productId)));
    }
}
