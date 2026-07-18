package com.campus.auth.security;


import org.springframework.beans.factory.annotation.Value;
import com.campus.auth.dto.UserInternalResponse;
import com.campus.common.security.SecuritySecretValidator;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {
    private final SecretKey key;
    private final long expireSeconds;

    public JwtTokenProvider(
        @Value("${security.jwt-secret}") String jwtSecret,
        @Value("${security.jwt-expire-seconds:86400}") long expireSeconds
    ) {
        this.key = Keys.hmacShaKeyFor(SecuritySecretValidator.requireJwtSecret(jwtSecret).getBytes(StandardCharsets.UTF_8));
        this.expireSeconds = expireSeconds;
    }

    public String generateToken(UserInternalResponse user) {
        Instant now = Instant.now();
        Instant expireAt = now.plusSeconds(expireSeconds);
        return Jwts.builder()
            .id(UUID.randomUUID().toString())
            .subject(String.valueOf(user.getId()))
            .claim("userId", String.valueOf(user.getId()))
            .claim("role", user.getRole())
            .claim("issuedAt", now.toEpochMilli())
            .claim("expireAt", expireAt.toEpochMilli())
            .issuedAt(Date.from(now))
            .expiration(Date.from(expireAt))
            .signWith(key)
            .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public Long getUserId(Claims claims) {
        Object userId = claims.get("userId");
        return Long.valueOf(String.valueOf(userId));
    }

    public String getJti(Claims claims) {
        return claims.getId();
    }

    public LocalDateTime getExpireAt(Claims claims) {
        return LocalDateTime.ofInstant(claims.getExpiration().toInstant(), ZoneId.systemDefault());
    }
}
