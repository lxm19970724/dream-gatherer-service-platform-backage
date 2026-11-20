package com.dreamgathererservice.dreamgathererserviceplatformbackage.config;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformRole;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.entity.PlatformUser;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.mapper.PlatformUserMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtFilter jwtFilter;
    private final PlatformUserMapper platformUserMapper;

    /** 支持 {noop}（演示）与 {bcrypt}（正式）两种密码前缀 */
    @Bean
    public PasswordEncoder passwordEncoder() {
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("bcrypt", new BCryptPasswordEncoder());
        encoders.put("noop", org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance());
        return new DelegatingPasswordEncoder("bcrypt", encoders);
    }

    /** 登录时从数据库加载平台账号 */
    @Bean
    public UserDetailsService userDetailsService() {
        return account -> {
            PlatformUser u = platformUserMapper.selectOne(
                    Wrappers.lambdaQuery(PlatformUser.class).eq(PlatformUser::getAccount, account));
            if (u == null) throw new UsernameNotFoundException("账号不存在");
            PlatformRole role = PlatformRole.of(u.getRole());
            return User.withUsername(u.getAccount())
                    .password(u.getPasswordHash())
                    .roles(role.code().toUpperCase())
                    .disabled("disabled".equals(u.getStatus()))
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsSource()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login", "/error").permitAll()
                        // Swagger UI 相关路径全部放行，否则访问文档会被拦截跳登录
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/swagger-resources/**", "/webjars/**").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /** Spring Security 层放行跨域预检请求 */
    private org.springframework.web.cors.CorsConfigurationSource corsSource() {
        org.springframework.web.cors.CorsConfiguration conf = new org.springframework.web.cors.CorsConfiguration();
        conf.addAllowedOriginPattern("*");
        conf.addAllowedMethod("*");
        conf.addAllowedHeader("*");
        conf.setAllowCredentials(true);
        org.springframework.web.cors.UrlBasedCorsConfigurationSource source =
                new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", conf);
        return source;
    }
}
