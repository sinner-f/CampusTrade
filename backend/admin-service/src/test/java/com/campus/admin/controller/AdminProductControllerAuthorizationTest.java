package com.campus.admin.controller;

import com.campus.admin.client.ProductClient;
import com.campus.admin.client.ReportClient;
import com.campus.admin.client.UserClient;
import com.campus.admin.service.AdminProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminProductController.class)
@ContextConfiguration(classes = {AdminProductController.class, AdminExceptionHandler.class})
@TestPropertySource(properties = "security.internal-token=test-internal-token-test-internal-token")
class AdminProductControllerAuthorizationTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminProductService adminProductService;

    @MockBean
    private ProductClient productClient;

    @MockBean
    private ReportClient reportClient;

    @MockBean
    private UserClient userClient;

    @Test
    void nonAdminRoleCannotApproveProductEvenIfGatewayRouteIsReached() throws Exception {
        mockMvc.perform(put("/api/v1/admin/products/88/approve")
                .header("X-User-Id", "18")
                .header("X-User-Role", "USER")
                .header("X-Internal-Token", "test-internal-token-test-internal-token"))
            .andExpect(status().isForbidden());

        verify(adminProductService, never()).approve(18L, 88L);
    }

    @Test
    void spoofedAdminHeadersWithoutGatewayTokenCannotApproveProduct() throws Exception {
        mockMvc.perform(put("/api/v1/admin/products/88/approve")
                .header("X-User-Id", "18")
                .header("X-User-Role", "ADMIN"))
            .andExpect(status().isForbidden());

        verify(adminProductService, never()).approve(18L, 88L);
    }
}
