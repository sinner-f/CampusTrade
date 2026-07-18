package com.campus.product.service;

import com.campus.common.exception.BusinessException;
import com.campus.product.client.FileClient;
import com.campus.product.client.UserClient;
import com.campus.product.dto.FileInfoResponse;
import com.campus.product.dto.ProductCreateRequest;
import com.campus.product.dto.ProductCreateResponse;
import com.campus.product.dto.ProductQueryRequest;
import com.campus.product.dto.ProductUpdateRequest;
import com.campus.product.dto.UserInternalResponse;
import com.campus.product.entity.Product;
import com.campus.product.entity.ProductAuditLog;
import com.campus.product.mapper.ProductAuditLogMapper;
import com.campus.product.mapper.ProductCategoryMapper;
import com.campus.product.mapper.ProductImageMapper;
import com.campus.product.mapper.ProductMapper;
import com.campus.product.service.impl.AiAuditAdapter;
import com.campus.product.service.impl.ProductServiceImpl;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceImplTest {
    @Test
    void listFiltersBySellerIdWhenProvided() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Product.class);
        ProductMapper productMapper = mock(ProductMapper.class);
        when(productMapper.selectPage(any(), any())).thenReturn(Page.of(1, 10));
        ProductService service = service(productMapper, mock(ProductImageMapper.class), mock(ProductAuditLogMapper.class),
            categoryMapper(true), userClient("NORMAL"), mock(FileClient.class));
        ProductQueryRequest request = new ProductQueryRequest();
        request.setSellerId(18L);

        service.list(request, null, null);

        ArgumentCaptor<Wrapper<Product>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(productMapper).selectPage(any(), wrapperCaptor.capture());
        assertThat(wrapperCaptor.getValue().getSqlSegment()).contains("seller_id");
    }

    @Test
    void adminListWithoutStatusDoesNotForceOnSaleFilter() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Product.class);
        ProductMapper productMapper = mock(ProductMapper.class);
        when(productMapper.selectPage(any(), any())).thenReturn(Page.of(1, 10));
        ProductService service = service(productMapper, mock(ProductImageMapper.class), mock(ProductAuditLogMapper.class),
            categoryMapper(true), userClient("NORMAL"), mock(FileClient.class));

        service.list(new ProductQueryRequest(), 1L, "ADMIN");

        ArgumentCaptor<Wrapper<Product>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(productMapper).selectPage(any(), wrapperCaptor.capture());
        assertThat(wrapperCaptor.getValue().getSqlSegment()).doesNotContain("status");
    }

    @Test
    void createRejectsBannedSeller() {
        UserClient userClient = mock(UserClient.class);
        when(userClient.getUser(18L)).thenReturn(user("BANNED"));
        ProductService service = service(mock(ProductMapper.class), mock(ProductImageMapper.class),
            mock(ProductAuditLogMapper.class), categoryMapper(true), userClient, mock(FileClient.class));

        assertThatThrownBy(() -> service.create(createRequest("这是一段干净描述"), 18L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("账号状态");
    }

    @Test
    void createRejectsImageUploadedByAnotherUser() {
        FileClient fileClient = mock(FileClient.class);
        when(fileClient.getInfo("/uploads/products/a.jpg")).thenReturn(file("/uploads/products/a.jpg", 99L));
        ProductService service = service(mock(ProductMapper.class), mock(ProductImageMapper.class),
            mock(ProductAuditLogMapper.class), categoryMapper(true), userClient("NORMAL"), fileClient);

        assertThatThrownBy(() -> service.create(createRequest("这是一段干净描述"), 18L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("图片");
    }

    @Test
    void createStoresPendingReviewProductAndAuditLogWhenRiskWordsAppear() {
        ProductMapper productMapper = mock(ProductMapper.class);
        ProductAuditLogMapper auditLogMapper = mock(ProductAuditLogMapper.class);
        FileClient fileClient = mock(FileClient.class);
        when(fileClient.getInfo("/uploads/products/a.jpg")).thenReturn(file("/uploads/products/a.jpg", 18L));
        ProductService service = service(productMapper, mock(ProductImageMapper.class), auditLogMapper,
            categoryMapper(true), userClient("NORMAL"), fileClient);
        when(productMapper.insert(any(Product.class))).thenAnswer(invocation -> {
            invocation.getArgument(0, Product.class).setId(88L);
            return 1;
        });

        ProductCreateResponse response = service.create(createRequest("这是一条违禁测试描述"), 18L);

        assertThat(response.getProductId()).isEqualTo(88L);
        assertThat(response.getStatus()).isEqualTo("PENDING_REVIEW");
        assertThat(response.getAuditResult()).isEqualTo("MANUAL_REVIEW");
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productMapper).insert(productCaptor.capture());
        assertThat(productCaptor.getValue().getStatus()).isEqualTo("PENDING_REVIEW");
        ArgumentCaptor<ProductAuditLog> logCaptor = ArgumentCaptor.forClass(ProductAuditLog.class);
        verify(auditLogMapper).insert(logCaptor.capture());
        assertThat(logCaptor.getValue().getReason()).contains("风险词");
    }

    @Test
    void updateRejectsNonOwnerUser() {
        ProductMapper productMapper = mock(ProductMapper.class);
        Product product = new Product();
        product.setId(88L);
        product.setSellerId(18L);
        product.setStatus("ON_SALE");
        when(productMapper.selectById(88L)).thenReturn(product);
        ProductService service = service(productMapper, mock(ProductImageMapper.class), mock(ProductAuditLogMapper.class),
            categoryMapper(true), userClient("NORMAL"), mock(FileClient.class));

        assertThatThrownBy(() -> service.update(88L, updateRequest(), 99L, "USER"))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("权限");
    }

    @Test
    void markSoldSetsStatusWhenActorIsOwner() {
        ProductMapper productMapper = mock(ProductMapper.class);
        Product product = new Product();
        product.setId(88L);
        product.setSellerId(18L);
        product.setStatus("ON_SALE");
        when(productMapper.selectById(88L)).thenReturn(product);
        ProductService service = service(productMapper, mock(ProductImageMapper.class), mock(ProductAuditLogMapper.class),
            categoryMapper(true), userClient("NORMAL"), mock(FileClient.class));

        service.markSold(88L, 18L);

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productMapper).updateById(productCaptor.capture());
        assertThat(productCaptor.getValue().getStatus()).isEqualTo("SOLD");
        assertThat(productCaptor.getValue().getSoldAt()).isNotNull();
    }

    @Test
    void updateStatusStoresReviewReasonAndOffShelfTime() {
        ProductMapper productMapper = mock(ProductMapper.class);
        Product product = new Product();
        product.setId(88L);
        product.setSellerId(18L);
        product.setStatus("PENDING_REVIEW");
        when(productMapper.selectById(88L)).thenReturn(product);
        ProductService service = service(productMapper, mock(ProductImageMapper.class), mock(ProductAuditLogMapper.class),
            categoryMapper(true), userClient("NORMAL"), mock(FileClient.class));

        service.updateStatus(88L, "OFF_SHELF", "管理员下架测试");

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productMapper).updateById(productCaptor.capture());
        assertThat(productCaptor.getValue().getAuditReason()).isEqualTo("管理员下架测试");
        assertThat(productCaptor.getValue().getOffShelfAt()).isNotNull();
    }

    @Test
    void updateStatusStoresSoldTimeAndClearsOffShelfTimeWhenBackOnSale() {
        ProductMapper productMapper = mock(ProductMapper.class);
        Product product = new Product();
        product.setId(88L);
        product.setSellerId(18L);
        product.setStatus("OFF_SHELF");
        product.setOffShelfAt(java.time.LocalDateTime.now().minusDays(1));
        when(productMapper.selectById(88L)).thenReturn(product);
        ProductService service = service(productMapper, mock(ProductImageMapper.class), mock(ProductAuditLogMapper.class),
            categoryMapper(true), userClient("NORMAL"), mock(FileClient.class));

        service.updateStatus(88L, "ON_SALE");
        service.updateStatus(88L, "SOLD");

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productMapper, org.mockito.Mockito.times(2)).updateById(productCaptor.capture());
        assertThat(productCaptor.getAllValues().get(0).getOffShelfAt()).isNull();
        assertThat(productCaptor.getAllValues().get(1).getSoldAt()).isNotNull();
    }

    private ProductService service(ProductMapper productMapper,
                                   ProductImageMapper imageMapper,
                                   ProductAuditLogMapper auditLogMapper,
                                   ProductCategoryMapper categoryMapper,
                                   UserClient userClient,
                                   FileClient fileClient) {
        return new ProductServiceImpl(productMapper, imageMapper, auditLogMapper, categoryMapper,
            userClient, fileClient, new AiAuditAdapter((title, description, userId, targetId) -> {
                com.campus.product.dto.AiAuditResponse response = new com.campus.product.dto.AiAuditResponse();
                response.setResult("PASS");
                response.setRiskLevel("LOW");
                response.setReason("AI 审核通过");
                return response;
            }));
    }

    private ProductCreateRequest createRequest(String description) {
        ProductCreateRequest request = new ProductCreateRequest();
        request.setTitle("二手书桌");
        request.setDescription(description);
        request.setPrice(new BigDecimal("88.00"));
        request.setCategoryCode("daily");
        request.setCondition("GOOD");
        request.setImageUrls(List.of("/uploads/products/a.jpg"));
        return request;
    }

    private ProductUpdateRequest updateRequest() {
        ProductUpdateRequest request = new ProductUpdateRequest();
        request.setTitle("二手书桌升级");
        request.setDescription("更新后的商品描述");
        request.setPrice(new BigDecimal("99.00"));
        request.setCategoryCode("daily");
        request.setCondition("GOOD");
        request.setImageUrls(List.of("/uploads/products/a.jpg"));
        return request;
    }

    private UserClient userClient(String status) {
        UserClient userClient = mock(UserClient.class);
        when(userClient.getUser(eq(18L))).thenReturn(user(status));
        return userClient;
    }

    private UserInternalResponse user(String status) {
        UserInternalResponse user = new UserInternalResponse();
        user.setId(18L);
        user.setNickname("卖家");
        user.setRole("USER");
        user.setStatus(status);
        return user;
    }

    private FileInfoResponse file(String url, Long uploaderId) {
        FileInfoResponse file = new FileInfoResponse();
        file.setUrl(url);
        file.setUploaderId(uploaderId);
        file.setFileType("PRODUCT_IMAGE");
        file.setStatus("NORMAL");
        return file;
    }

    private ProductCategoryMapper categoryMapper(boolean exists) {
        ProductCategoryMapper mapper = mock(ProductCategoryMapper.class);
        when(mapper.existsEnabledByCode(eq("daily"))).thenReturn(exists);
        return mapper;
    }
}
