package com.campus.favorite.service;

import com.campus.common.exception.BusinessException;
import com.campus.favorite.client.ProductClient;
import com.campus.favorite.client.UserClient;
import com.campus.favorite.dto.ProductSummaryResponse;
import com.campus.favorite.dto.UserInternalResponse;
import com.campus.favorite.entity.Favorite;
import com.campus.favorite.mapper.FavoriteMapper;
import com.campus.favorite.service.impl.FavoriteServiceImpl;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FavoriteServiceImplTest {
    @Test
    void addFavoriteIsIdempotentWhenAlreadyExists() {
        FavoriteMapper favoriteMapper = mock(FavoriteMapper.class);
        when(favoriteMapper.selectOne(any())).thenReturn(existingFavorite());
        FavoriteService service = new FavoriteServiceImpl(favoriteMapper, userClient("NORMAL"), productClient("ON_SALE"));

        service.addFavorite(18L, 88L);

        verify(favoriteMapper, never()).insert(any(Favorite.class));
    }

    @Test
    void addFavoriteRejectsUnavailableProduct() {
        FavoriteService service = new FavoriteServiceImpl(mock(FavoriteMapper.class), userClient("NORMAL"), productClient("SOLD"));

        assertThatThrownBy(() -> service.addFavorite(18L, 88L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("在售");
    }

    private Favorite existingFavorite() {
        Favorite favorite = new Favorite();
        favorite.setId(1L);
        favorite.setUserId(18L);
        favorite.setProductId(88L);
        return favorite;
    }

    private UserClient userClient(String status) {
        UserClient userClient = mock(UserClient.class);
        UserInternalResponse user = new UserInternalResponse();
        user.setId(18L);
        user.setStatus(status);
        when(userClient.getUser(18L)).thenReturn(user);
        return userClient;
    }

    private ProductClient productClient(String status) {
        ProductClient productClient = mock(ProductClient.class);
        ProductSummaryResponse product = new ProductSummaryResponse();
        product.setId(88L);
        product.setSellerId(99L);
        product.setStatus(status);
        when(productClient.getProduct(88L)).thenReturn(product);
        return productClient;
    }
}
