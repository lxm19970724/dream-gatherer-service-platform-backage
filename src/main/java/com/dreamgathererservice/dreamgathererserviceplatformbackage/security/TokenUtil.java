package com.dreamgathererservice.dreamgathererserviceplatformbackage.security;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 令牌吊销工具：判定 token 是否已登出或账号版本已变更 */
@Component
@RequiredArgsConstructor
public class TokenUtil {
    private final JwtUtil jwtUtil;
    private final TokenRevocationStore store;

    public boolean isInvalidated(String token, Claims claims) {
        if (store.isRevoked(claims.get("jti", String.class))) return true;
        Long ver = claims.get("ver", Long.class);
        if (ver == null) return true; // 老 token 无版本号，强制重登
        return store.isStale(claims.getSubject(), ver);
    }

    public long currentEpoch(String account) {
        return store.epochOf(account);
    }

    public void bump(String account) {
        store.bump(account);
    }

    public void revoke(String token) {
        try {
            Claims claims = jwtUtil.parse(token);
            String jti = claims.get("jti", String.class);
            if (jti != null) store.revoke(jti, claims.getExpiration().getTime());
        } catch (Exception ignored) {
        }
    }
}
