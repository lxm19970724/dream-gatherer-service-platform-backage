package com.dreamgathererservice.dreamgathererserviceplatformbackage.util;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.TokenRevocationStore;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/** JWT 生成与解析（jjwt 0.12.x API） */
@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration}")
    private long expiration;

    private final TokenRevocationStore revocationStore;

    public JwtUtil(TokenRevocationStore revocationStore) {
        this.revocationStore = revocationStore;
    }

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generate(String account, String name, String role) {
        return Jwts.builder()
                .subject(account)
                .claim("name", name)
                .claim("role", role)
                .claim("jti", UUID.randomUUID().toString())
                .claim("ver", revocationStore.epochOf(account))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key())
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
