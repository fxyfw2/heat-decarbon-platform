package com.lvbosen.thermal.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 签发与解析。令牌无刷新机制，有效期由配置决定，登出后通过 jti 加入黑名单。
 */
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties properties;

    private SecretKey secretKey;

    @PostConstruct
    void init() {
        this.secretKey = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成访问令牌，subject 为用户名，附加用户 ID 与 jti。
     */
    public String generateToken(LoginUser loginUser) {
        Instant now = Instant.now();
        Instant expiry = now.plus(properties.getExpireHours(), ChronoUnit.HOURS);
        return Jwts.builder()
                .issuer(properties.getIssuer())
                .subject(loginUser.getUsername())
                .claim("uid", loginUser.getUserId())
                .id(UUID.randomUUID().toString().replace("-", ""))
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(secretKey)
                .compact();
    }

    /**
     * 解析并校验令牌签名、签发方与有效期，失败时抛出 JJWT 异常。
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(properties.getIssuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpireSeconds() {
        return properties.getExpireHours() * 3600L;
    }
}
