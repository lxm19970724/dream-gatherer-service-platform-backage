package com.dreamgathererservice.dreamgathererserviceplatformbackage.security;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** 当前登录主体，JWT 过滤器解析后放入 SecurityContext */
@Data
public class LoginUser implements UserDetails {
    private String account;
    private String name;
    private String role;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return account;
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }

    /** 便捷方法：从 SecurityContext 取当前登录用户 */
    public static LoginUser current() {
        var ctx = SecurityContextHolder.getContext();
        if (ctx.getAuthentication() == null) return null;
        Object principal = ctx.getAuthentication().getPrincipal();
        return principal instanceof LoginUser ? (LoginUser) principal : null;
    }
}
