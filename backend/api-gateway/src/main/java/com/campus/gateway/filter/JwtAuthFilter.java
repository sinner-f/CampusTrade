package com.campus.gateway.filter;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.security.SecuritySecretValidator;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {
    private final SecretKey jwtKey;
    private final String internalToken;
    private final List<String> publicAuthPaths = List.of(
        "/api/v1/auth/verification-code",
        "/api/v1/auth/register",
        "/api/v1/auth/login"
    );

    public JwtAuthFilter(
        @Value("${security.jwt-secret}") String jwtSecret,
        @Value("${security.internal-token}") String internalToken
    ) {
        this.jwtKey = Keys.hmacShaKeyFor(SecuritySecretValidator.requireJwtSecret(jwtSecret).getBytes(StandardCharsets.UTF_8));
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        if (HttpMethod.OPTIONS.equals(method)) {
            return chain.filter(exchange);
        }

        String authorization = request.getHeaders().getFirst(SecurityConstants.AUTHORIZATION_HEADER);
        if (isPublicRoute(path, method) && (authorization == null || !authorization.startsWith(SecurityConstants.BEARER_PREFIX))) {
            return chain.filter(exchange);
        }
        if (authorization == null || !authorization.startsWith(SecurityConstants.BEARER_PREFIX)) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        Claims claims;
        try {
            String token = authorization.substring(SecurityConstants.BEARER_PREFIX.length());
            claims = Jwts.parser().verifyWith(jwtKey).build().parseSignedClaims(token).getPayload();
        } catch (RuntimeException ex) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        String userId = String.valueOf(claims.get("userId"));
        String role = String.valueOf(claims.get("role"));
        if (isAdminRoute(path) && !"ADMIN".equals(role)) {
            return reject(exchange, HttpStatus.FORBIDDEN);
        }

        ServerHttpRequest mutatedRequest = request.mutate()
            .headers(headers -> {
                headers.set(SecurityConstants.USER_ID_HEADER, userId);
                headers.set(SecurityConstants.USER_ROLE_HEADER, role);
                headers.set(SecurityConstants.INTERNAL_TOKEN_HEADER, internalToken);
            })
            .build();
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private boolean isPublicRoute(String path, HttpMethod method) {
        if (publicAuthPaths.contains(path)) {
            return true;
        }
        if (path.startsWith("/api/v1/categories/") || "/api/v1/categories".equals(path)) {
            return HttpMethod.GET.equals(method);
        }
        if (path.startsWith("/api/v1/products/") || "/api/v1/products".equals(path)) {
            return HttpMethod.GET.equals(method);
        }
        return path.matches("^/api/v1/users/\\d+$") && HttpMethod.GET.equals(method);
    }

    private boolean isAdminRoute(String path) {
        return path.startsWith("/api/v1/admin/");
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }
}
