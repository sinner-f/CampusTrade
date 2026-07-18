package com.campus.ai.client;

import com.campus.ai.properties.DeepSeekProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DeepSeekClientTest {
    @Test
    void missingApiKeyIsRejectedBeforeCallingDeepSeek() {
        DeepSeekClient client = new DeepSeekClient(properties(""), new ObjectMapper(), new RestTemplate());

        assertThatThrownBy(() -> client.chat("hello"))
            .isInstanceOf(DeepSeekClientException.class)
            .hasMessageContaining("API Key");
    }

    @Test
    void chatReturnsFirstMessageContentFromDeepSeekResponse() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        DeepSeekClient client = new DeepSeekClient(properties("local-test-key"), new ObjectMapper(), restTemplate);
        server.expect(requestTo("https://api.deepseek.com/chat/completions"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer local-test-key"))
            .andExpect(jsonPath("$.model").value("deepseek-chat"))
            .andExpect(jsonPath("$.messages[0].content").value("生成商品文案"))
            .andRespond(withSuccess("""
                {"choices":[{"message":{"content":"{\\"title\\":\\"键盘\\",\\"description\\":\\"九成新\\"}"}}]}
                """, MediaType.APPLICATION_JSON));

        String content = client.chat("生成商品文案");

        assertThat(content).contains("\"title\":\"键盘\"");
        server.verify();
    }

    @Test
    void emptyChoicesResponseReturnsUserSafeFailure() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        DeepSeekClient client = new DeepSeekClient(properties("local-test-key"), new ObjectMapper(), restTemplate);
        server.expect(requestTo("https://api.deepseek.com/chat/completions"))
            .andRespond(withSuccess("{\"choices\":[]}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.chat("生成商品文案"))
            .isInstanceOf(DeepSeekClientException.class)
            .hasMessageContaining("响应内容为空");
        server.verify();
    }

    @Test
    void transportFailureReturnsUserSafeFailureWithoutSecret() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        DeepSeekClient client = new DeepSeekClient(properties("local-test-key"), new ObjectMapper(), restTemplate);
        server.expect(requestTo("https://api.deepseek.com/chat/completions"))
            .andRespond(withServerError());

        assertThatThrownBy(() -> client.chat("生成商品文案"))
            .isInstanceOf(DeepSeekClientException.class)
            .hasMessageContaining("调用失败")
            .hasMessageNotContaining("local-test-key");
        server.verify();
    }

    private DeepSeekProperties properties(String apiKey) {
        DeepSeekProperties properties = new DeepSeekProperties();
        properties.setApiKey(apiKey);
        properties.setBaseUrl("https://api.deepseek.com/");
        properties.setModel("deepseek-chat");
        properties.setTimeoutSeconds(10);
        return properties;
    }
}
