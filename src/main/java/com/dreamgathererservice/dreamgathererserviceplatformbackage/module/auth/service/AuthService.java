package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.BusinessException;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformRole;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.dto.LoginReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.dto.PasswordReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.vo.LoginVO;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.vo.MeVO;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.entity.PlatformUser;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.mapper.PlatformUserMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.LoginUser;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.TokenUtil;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.JwtUtil;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.LogHelper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.PasswordGenerator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final PlatformUserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder encoder;
    private final PasswordGenerator passwordGenerator;
    private final LogHelper logHelper;
    private final TokenUtil tokenUtil;

    @Transactional
    public LoginVO login(LoginReq req, HttpServletRequest http) {
        PlatformUser u = userMapper.selectOne(
                Wrappers.lambdaQuery(PlatformUser.class).eq(PlatformUser::getAccount, req.getAccount()));
        boolean ok = u != null
                && "active".equals(u.getStatus())
                && encoder.matches(req.getPassword(), u.getPasswordHash());
        if (!ok) {
            logHelper.login(req.getAccount(), false, ipOf(http), http.getHeader("User-Agent"), "控制台");
            throw new BusinessException(401, "账号或密码错误，或账号已停用");
        }
        u.setLastLogin(LocalDateTime.now());
        userMapper.updateById(u);
        logHelper.login(u.getAccount(), true, ipOf(http), http.getHeader("User-Agent"), "控制台");
        String token = jwtUtil.generate(u.getAccount(), u.getName(), u.getRole());
        return new LoginVO(token, u.getAccount(), u.getName(), u.getRole());
    }

    public MeVO me() {
        LoginUser cur = LoginUser.current();
        if (cur == null) throw new BusinessException(401, "未登录");
        PlatformRole role = PlatformRole.of(cur.getRole());
        return new MeVO(cur.getAccount(), cur.getName(), role.code(), role.getLabel(), role.actions());
    }

    @Transactional
    public void changePassword(PasswordReq req) {
        LoginUser cur = LoginUser.current();
        if (cur == null) throw new BusinessException(401, "未登录");
        PlatformUser u = userMapper.selectOne(
                Wrappers.lambdaQuery(PlatformUser.class).eq(PlatformUser::getAccount, cur.getAccount()));
        if (u == null) throw new BusinessException("当前账号不存在");
        if (!encoder.matches(req.getOldPassword(), u.getPasswordHash())) {
            throw new BusinessException("原密码不正确");
        }
        u.setPasswordHash(passwordGenerator.hash(req.getNewPassword()));
        userMapper.updateById(u);
        // 密码变更后该账号所有旧 token 立即失效
        tokenUtil.bump(u.getAccount());
        logHelper.operation("修改本人密码", u.getAccount(), u.getName());
    }

    private String ipOf(HttpServletRequest http) {
        String ip = http.getHeader("X-Forwarded-For");
        return ip == null || ip.isBlank() ? http.getRemoteAddr() : ip.split(",")[0].trim();
    }
}
