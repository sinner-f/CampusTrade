package com.campus.favorite.client;

import com.campus.favorite.dto.ProductSummaryResponse;
import java.util.List;

public interface ProductClient {
    ProductSummaryResponse getProduct(Long productId);

    List<ProductSummaryResponse> getProducts(List<Long> productIds);
}
