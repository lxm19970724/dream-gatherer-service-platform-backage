package com.dreamgathererservice.dreamgathererserviceplatformbackage.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存版令牌吊销表（无 Redis 依赖）。
 * 1) jti 黑名单：登出时精确吊销单个 token；
 * 2) 账号 epoch：角色/状态/密码变更时 +1，使该账号全部旧 token 失效。
 * 生产多实例请替换为 Redis，对外接口保持不变。
 */
@Component
public class TokenRevocationStore {
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();
    private final Map<String, Long> epochs = new ConcurrentHashMap<>();

    public void revoke(String jti, long expMillis) {
        if (jti == null || jti.isBlank()) return;
        blacklist.put(jti, expMillis);
        purgeExpired();
    }

    public boolean isRevoked(String jti) {
        if (jti == null || jti.isBlank()) return false;
        Long exp = blacklist.get(jti);
        if (exp == null) return false;
        if (exp <= System.currentTimeMillis()) {
            blacklist.remove(jti);
            return false;
        }
        return true;
    }

    public long epochOf(String account) {
        return epochs.getOrDefault(account, 0L);
    }

    public long bump(String account) {
        if (account == null) return 0L;
        long next = epochs.getOrDefault(account, 0L) + 1;
        epochs.put(account, next);
        return next;
    }

    public boolean isStale(String account, long presentedEpoch) {
        return presentedEpoch != epochOf(account);
    }

    private void purgeExpired() {
        long now = System.currentTimeMillis();
        blacklist.entrySet().removeIf(e -> e.getValue() <= now);
    }

    public int blacklistSize() {
        purgeExpired();
        return blacklist.size();
    }
}
