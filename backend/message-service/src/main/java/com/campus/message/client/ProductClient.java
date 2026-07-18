package com.campus.message.client;

import com.campus.message.dto.ProductSummaryResponse;
import java.util.List;

public interface ProductClient {
    ProductSummaryResponse getProduct(Long productId);

    List<ProductSummaryResponse> getProducts(List<Long> productIds);
}
