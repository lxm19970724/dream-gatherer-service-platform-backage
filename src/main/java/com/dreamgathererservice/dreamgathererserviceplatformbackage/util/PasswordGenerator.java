package com.dreamgathererservice.dreamgathererserviceplatformbackage.util;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.security.SecureRandom;

/** 生成初始/重置密码，并统一做加密 */
@Component
public class PasswordGenerator {
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#!";
    private final SecureRandom random = new SecureRandom();
    private final PasswordEncoder encoder;

    public PasswordGenerator(PasswordEncoder encoder) {
        this.encoder = encoder;
    }

    /** 明文密码：Xy@2026# + 6 位随机字符 */
    public String randomPlain() {
        StringBuilder sb = new StringBuilder("Xy@2026#");
        for (int i = 0; i < 6; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    public String hash(String raw) {
        return encoder.encode(raw);
    }

    public boolean matches(String raw, String hash) {
        return encoder.matches(raw, hash);
    }
}
