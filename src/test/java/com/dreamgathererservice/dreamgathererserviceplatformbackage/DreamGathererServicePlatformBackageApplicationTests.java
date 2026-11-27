package com.dreamgathererservice.dreamgathererserviceplatformbackage;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 上下文加载冒烟测试。
 * 主配置的 JWT_SECRET/DB_PASSWORD 为必填环境变量（安全默认，第2步改造），
 * 测试内联注入占位值，避免依赖本地 gitignore 的 application-local.yaml。
 */
@SpringBootTest(properties = {
        "JWT_SECRET=test-only-secret-key-for-context-load-32chars-minimum",
        "DB_PASSWORD=test-only-password"
})
class DreamGathererServicePlatformBackageApplicationTests {

    @Test
    void contextLoads() {
    }
}
