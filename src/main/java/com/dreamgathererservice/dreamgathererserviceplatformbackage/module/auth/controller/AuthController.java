package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.controller;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.R;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.TokenUtil;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.dto.LoginReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.dto.PasswordReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.service.AuthService;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.vo.LoginVO;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.vo.MeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "01-认证", description = "登录、当前账号、修改密码")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final TokenUtil tokenUtil;

    @Operation(summary = "登录", description = "账号密码登录，成功返回 JWT token；无需 Bearer 认证")
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginReq req, HttpServletRequest http) {
        return R.ok(authService.login(req, http));
    }

    @Operation(summary = "当前账号信息", description = "返回当前登录账号及可用操作列表")
    @GetMapping("/me")
    public R<MeVO> me() {
        return R.ok(authService.me());
    }

    @Operation(summary = "修改密码", description = "校验原密码后修改为新密码")
    @PutMapping("/password")
    public R<Void> changePassword(@Valid @RequestBody PasswordReq req) {
        authService.changePassword(req);
        return R.ok();
    }

    @Operation(summary = "登出", description = "服务端吊销当前 token，立即失效")
    @PostMapping("/logout")
    public R<Void> logout(HttpServletRequest http) {
        String auth = http.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            tokenUtil.revoke(auth.substring(7));
        }
        return R.ok();
    }
}
