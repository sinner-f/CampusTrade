package com.campus.gateway.filter;

import com.campus.common.constant.SecurityConstants;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtAuthFilterTest {
    private static final String SECRET = "test-secret-test-secret-test-secret-test-secret";
    private static final String INTERNAL_TOKEN = "test-internal-token-test-internal-token";

    @Test
    void protectedRouteWithoutTokenReturnsUnauthorized() {
        JwtAuthFilter filter = new JwtAuthFilter(SECRET, INTERNAL_TOKEN);
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/favorites").build()
        );

        StepVerifier.create(filter.filter(exchange, passThroughChain()))
            .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void userTokenCannotAccessAdminRoute() {
        JwtAuthFilter filter = new JwtAuthFilter(SECRET, INTERNAL_TOKEN);
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/admin/products")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token("42", "USER"))
                .build()
        );

        StepVerifier.create(filter.filter(exchange, passThroughChain()))
            .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void validAdminTokenAddsDownstreamHeaders() {
        JwtAuthFilter filter = new JwtAuthFilter(SECRET, INTERNAL_TOKEN);
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/admin/products")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token("7", "ADMIN"))
                .build()
        );
        CapturingChain chain = new CapturingChain();

        StepVerifier.create(filter.filter(exchange, chain))
            .verifyComplete();

        assertThat(chain.exchange.getRequest().getHeaders().getFirst("X-User-Id")).isEqualTo("7");
        assertThat(chain.exchange.getRequest().getHeaders().getFirst("X-User-Role")).isEqualTo("ADMIN");
        assertThat(chain.exchange.getRequest().getHeaders().getFirst(SecurityConstants.INTERNAL_TOKEN_HEADER)).isEqualTo(INTERNAL_TOKEN);
    }

    @Test
    void publicProductRouteWithTokenAddsOptionalUserHeaders() {
        JwtAuthFilter filter = new JwtAuthFilter(SECRET, INTERNAL_TOKEN);
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/products/88")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token("18", "USER"))
                .build()
        );
        CapturingChain chain = new CapturingChain();

        StepVerifier.create(filter.filter(exchange, chain))
            .verifyComplete();

        assertThat(chain.exchange.getRequest().getHeaders().getFirst("X-User-Id")).isEqualTo("18");
        assertThat(chain.exchange.getRequest().getHeaders().getFirst("X-User-Role")).isEqualTo("USER");
    }

    @Test
    void generateDescriptionWithoutTokenReturnsUnauthorized() {
        JwtAuthFilter filter = new JwtAuthFilter(SECRET, INTERNAL_TOKEN);
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.post("/api/v1/ai/generate-description").build()
        );

        StepVerifier.create(filter.filter(exchange, passThroughChain()))
            .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void auditContentWithoutTokenStaysProtected() {
        JwtAuthFilter filter = new JwtAuthFilter(SECRET, INTERNAL_TOKEN);
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.post("/api/v1/ai/audit-content").build()
        );

        StepVerifier.create(filter.filter(exchange, passThroughChain()))
            .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void rejectsLocalDefaultInternalToken() {
        assertThatThrownBy(() -> new JwtAuthFilter(SECRET, "local-internal-secret"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("security.internal-token");
    }

    private String token(String userId, String role) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(userId)
            .claim("userId", userId)
            .claim("role", role)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(3600)))
            .signWith(key)
            .compact();
    }

    private GatewayFilterChain passThroughChain() {
        return exchange -> Mono.empty();
    }

    private static class CapturingChain implements GatewayFilterChain {
        private org.springframework.web.server.ServerWebExchange exchange;

        @Override
        public Mono<Void> filter(org.springframework.web.server.ServerWebExchange exchange) {
            this.exchange = exchange;
            return Mono.empty();
        }
    }
}
