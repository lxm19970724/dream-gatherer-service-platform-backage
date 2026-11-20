package com.dreamgathererservice.dreamgathererserviceplatformbackage.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 文档配置。
 * 关键点：全局声明一个 HTTP Bearer JWT 安全方案，Swagger UI 上才会出现
 * 右上角「Authorize」按钮，填入 /api/auth/login 返回的 token 后即可调试需要登录的接口。
 */
@Configuration
public class OpenApiConfig {

    /** 安全方案名，需和 @SecurityRequirement 里的名字一致 */
    public static final String SECURITY_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        // 1) 定义安全方案：HTTP Bearer + JWT，放在请求头 Authorization 中
        SecurityScheme securityScheme = new SecurityScheme()
                .name(SECURITY_SCHEME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .in(SecurityScheme.In.HEADER)
                .description("填入登录接口返回的 token（不要带 Bearer 前缀，Swagger 会自动加）");

        // 2) 全局套用该安全方案：所有接口默认显示「需要认证」的小锁
        SecurityRequirement securityRequirement = new SecurityRequirement().addList(SECURITY_SCHEME);

        return new OpenAPI()
                .info(new Info()
                        .title("星渊租户分发平台 API")
                        .version("1.0")
                        .description("租户分发 · 一单一价 · 动作级权限<br/><br/>"
                                + "使用步骤：① 先调 POST /api/auth/login 拿 token；"
                                + "② 点右上角 Authorize 粘贴 token；③ 再调其他接口即可。")
                        .contact(new Contact().name("技术支持").email("dev@xingyuan")))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME, securityScheme))
                .addSecurityItem(securityRequirement);
    }
}
