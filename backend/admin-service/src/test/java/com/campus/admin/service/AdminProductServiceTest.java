package com.campus.admin.service;

import com.campus.admin.client.ProductClient;
import com.campus.admin.dto.ProductSummaryResponse;
import com.campus.admin.mapper.AdminOperationLogMapper;
import com.campus.admin.service.impl.AdminProductServiceImpl;
import com.campus.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminProductServiceTest {
    @Test
    void offShelfOnlyAllowsOnSaleProducts() {
        ProductClient productClient = mock(ProductClient.class);
        ProductSummaryResponse product = new ProductSummaryResponse();
        product.setId(88L);
        product.setStatus("PENDING_REVIEW");
        when(productClient.getProduct(88L)).thenReturn(product);
        AdminProductService service = new AdminProductServiceImpl(productClient, mock(AdminOperationLogMapper.class));

        assertThatThrownBy(() -> service.offShelf(9L, 88L, "违规信息"))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("在售");
        verify(productClient, never()).updateStatus(88L, "OFF_SHELF", "违规信息");
    }
}
