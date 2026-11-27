package com.dreamgathererservice.dreamgathererserviceplatformbackage.config;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.LoginUser;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.TokenUtil;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/** 从 Authorization: Bearer xxx 解析 JWT，构建登录主体；校验令牌吊销状态 */
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final TokenUtil tokenUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = jwtUtil.parse(token);
                // 登出或角色/密码/状态变更后旧 token 立即失效
                if (tokenUtil.isInvalidated(token, claims)) {
                    SecurityContextHolder.clearContext();
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":4011,\"message\":\"会话已失效，请重新登录\"}");
                    return;
                }
                LoginUser user = new LoginUser();
                user.setAccount(claims.getSubject());
                user.setName(claims.get("name", String.class));
                user.setRole(claims.get("role", String.class));
                var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception ignored) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
