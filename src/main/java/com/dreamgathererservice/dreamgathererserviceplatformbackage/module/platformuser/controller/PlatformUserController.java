package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.controller;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.R;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.dto.PlatformUserCreateReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.service.PlatformUserService;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.vo.PlatformUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "06-平台用户", description = "维护人员账号管理，仅初始管理员可写")
@RestController
@RequestMapping("/api/platform-users")
@RequiredArgsConstructor
public class PlatformUserController {
    private final PlatformUserService userService;

    @Operation(summary = "平台账号列表", description = "不返回密码")
    @GetMapping
    public R<List<PlatformUserVO>> list() {
        return R.ok(userService.list());
    }

    @Operation(summary = "新增平台账号", description = "自动生成账号与初始密码，分配角色")
    @PostMapping
    public R<PlatformUserService.CreateResult> add(@Valid @RequestBody PlatformUserCreateReq req) {
        return R.ok(userService.add(req));
    }

    @Operation(summary = "启用/停用账号", description = "停用后无法登录")
    @PatchMapping("/{id}/status")
    public R<Void> toggle(@PathVariable Long id) {
        userService.toggle(id);
        return R.ok();
    }

    @Operation(summary = "重置平台账号密码", description = "返回一次性明文密码")
    @PostMapping("/{id}/reset-password")
    public R<PlatformUserService.ResetPwdResult> resetPassword(@PathVariable Long id) {
        return R.ok(userService.resetPassword(id));
    }
}
