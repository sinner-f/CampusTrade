package com.campus.product.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.exception.BusinessException;
import com.campus.product.client.MessageClient;
import com.campus.product.dto.OrderCreateRequest;
import com.campus.product.entity.Product;
import com.campus.product.entity.ProductOrder;
import com.campus.product.mapper.ProductImageMapper;
import com.campus.product.mapper.ProductMapper;
import com.campus.product.mapper.ProductOrderMapper;
import com.campus.product.service.impl.OrderServiceImpl;
import java.math.BigDecimal;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DuplicateKeyException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceImplTest {
    @BeforeAll
    static void initMybatisMetadata() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Product.class);
        TableInfoHelper.initTableInfo(assistant, ProductOrder.class);
    }

    @Test
    void createMarksProductOffShelfWhileOrderIsPending() {
        ProductOrderMapper orderMapper = mock(ProductOrderMapper.class);
        ProductService productService = mock(ProductService.class);
        when(orderMapper.exists(any())).thenReturn(false);
        when(orderMapper.insert(any(ProductOrder.class))).thenAnswer(invocation -> {
            invocation.getArgument(0, ProductOrder.class).setId(88L);
            return 1;
        });
        OrderService service = service(orderMapper, productMapper(onSaleProduct()), productService);

        service.create(createRequest(1001L), 3L);

        verify(productService).updateStatus(1001L, "OFF_SHELF");
    }

    @Test
    void createConvertsDuplicateActiveOrderToBusinessException() {
        ProductOrderMapper orderMapper = mock(ProductOrderMapper.class);
        when(orderMapper.exists(any())).thenReturn(false);
        when(orderMapper.insert(any(ProductOrder.class))).thenThrow(new DuplicateKeyException("duplicate active order"));
        OrderService service = service(orderMapper, productMapper(onSaleProduct()), mock(ProductService.class));

        assertThatThrownBy(() -> service.create(createRequest(1001L), 3L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("进行中的订单");
    }

    @Test
    void listRejectsInvalidRole() {
        OrderService service = service(mock(ProductOrderMapper.class), mock(ProductMapper.class), mock(ProductService.class));

        assertThatThrownBy(() -> service.list("admin", null, 3L, 1, 10))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("订单角色");
    }

    @Test
    void listClampsPageAndSize() {
        ProductOrderMapper orderMapper = mock(ProductOrderMapper.class);
        Page<ProductOrder> emptyPage = Page.of(1, 50);
        when(orderMapper.selectPage(any(), any())).thenReturn(emptyPage);
        OrderService service = service(orderMapper, mock(ProductMapper.class), mock(ProductService.class));

        service.list("buyer", null, 3L, 0, 500);

        ArgumentCaptor<Page<ProductOrder>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(orderMapper).selectPage(pageCaptor.capture(), any(Wrapper.class));
        assertThat(pageCaptor.getValue().getCurrent()).isEqualTo(1);
        assertThat(pageCaptor.getValue().getSize()).isEqualTo(50);
    }

    @Test
    void acceptMarksProductOffShelf() {
        ProductOrderMapper orderMapper = mock(ProductOrderMapper.class);
        ProductOrder order = order(88L, 1001L, 3L, 2L, "PENDING");
        when(orderMapper.selectById(88L)).thenReturn(order);
        ProductService productService = mock(ProductService.class);
        OrderService service = service(orderMapper, mock(ProductMapper.class), productService);

        service.accept(88L, 2L);

        verify(productService).updateStatus(1001L, "OFF_SHELF");
    }

    private OrderService service(ProductOrderMapper orderMapper, ProductMapper productMapper, ProductService productService) {
        return new OrderServiceImpl(
            orderMapper,
            productMapper,
            mock(ProductImageMapper.class),
            productService,
            mock(MessageClient.class)
        );
    }

    private ProductMapper productMapper(Product product) {
        ProductMapper productMapper = mock(ProductMapper.class);
        when(productMapper.selectById(eq(product.getId()))).thenReturn(product);
        return productMapper;
    }

    private Product onSaleProduct() {
        Product product = new Product();
        product.setId(1001L);
        product.setSellerId(2L);
        product.setTitle("九成新 iPhone 13");
        product.setPrice(new BigDecimal("2500.00"));
        product.setStatus("ON_SALE");
        return product;
    }

    private ProductOrder order(Long id, Long productId, Long buyerId, Long sellerId, String status) {
        ProductOrder order = new ProductOrder();
        order.setId(id);
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(sellerId);
        order.setStatus(status);
        order.setPrice(new BigDecimal("2500.00"));
        return order;
    }

    private OrderCreateRequest createRequest(Long productId) {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setProductId(productId);
        request.setRemark("我想购买");
        return request;
    }
}
