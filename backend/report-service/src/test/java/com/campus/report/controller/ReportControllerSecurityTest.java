package com.campus.report.controller;

import com.campus.report.client.MessageClient;
import com.campus.report.client.ProductClient;
import com.campus.report.client.UserClient;
import com.campus.report.dto.ReportCreateRequest;
import com.campus.report.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
@ContextConfiguration(classes = {ReportController.class, ReportExceptionHandler.class})
@TestPropertySource(properties = "security.internal-token=test-internal-token-test-internal-token")
class ReportControllerSecurityTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;

    @MockBean
    private ProductClient productClient;

    @MockBean
    private UserClient userClient;

    @MockBean
    private MessageClient messageClient;

    @Test
    void spoofedUserHeaderWithoutGatewayTokenCannotSubmitReport() throws Exception {
        mockMvc.perform(post("/api/v1/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .header("X-User-Id", "42"))
            .andExpect(status().isForbidden());

        verify(reportService, never()).submit(eq(42L), any(ReportCreateRequest.class));
    }
}
