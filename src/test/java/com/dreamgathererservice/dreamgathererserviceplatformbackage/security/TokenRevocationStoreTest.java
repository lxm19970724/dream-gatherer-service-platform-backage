package com.dreamgathererservice.dreamgathererserviceplatformbackage.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 平台令牌吊销表单元测试（P0-3） */
class TokenRevocationStoreTest {

    @Test
    void revokeAndExpire() {
        TokenRevocationStore store = new TokenRevocationStore();
        store.revoke("jti-1", System.currentTimeMillis() + 60_000);
        assertTrue(store.isRevoked("jti-1"));
        assertFalse(store.isRevoked("jti-2"));

        store.revoke("jti-old", System.currentTimeMillis() - 1000);
        assertFalse(store.isRevoked("jti-old"), "过期条目应失效");
    }

    @Test
    void bumpInvalidatesPriorTokens() {
        TokenRevocationStore store = new TokenRevocationStore();
        long v0 = store.epochOf("super1");
        store.bump("super1");
        long v1 = store.epochOf("super1");

        assertTrue(store.isStale("super1", v0));
        assertFalse(store.isStale("super1", v1));
        assertFalse(store.isStale("super2", v0));
    }
}
