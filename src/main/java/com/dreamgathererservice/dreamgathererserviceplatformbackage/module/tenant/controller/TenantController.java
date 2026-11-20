package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.controller;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PageResult;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.R;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto.PriceReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto.RenewReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto.TenantCreateReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.service.TenantService;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.vo.TenantVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "02-租户管理", description = "租户列表、新建、续费、锁定、重置密码、一单一价调价")
@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {
    private final TenantService tenantService;

    @Operation(summary = "租户列表", description = "按关键字/状态筛选，分页返回")
    @GetMapping
    public R<PageResult<TenantVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(tenantService.list(keyword, status, page, size));
    }

    @Operation(summary = "新建租户", description = "生成管理员账号与初始密码；约定优惠价时自动生成待审批申请")
    @PostMapping
    public R<TenantService.AddTenantResult> add(@Valid @RequestBody TenantCreateReq req) {
        return R.ok(tenantService.add(req));
    }

    @Operation(summary = "租户续费", description = "按该租户成交价折算金额，顺延到期日")
    @PostMapping("/{id}/renew")
    public R<Void> renew(@PathVariable String id, @Valid @RequestBody RenewReq req) {
        tenantService.renew(id, req);
        return R.ok();
    }

    @Operation(summary = "锁定/解锁租户", description = "切换租户状态")
    @PatchMapping("/{id}/status")
    public R<Void> toggle(@PathVariable String id) {
        tenantService.toggle(id);
        return R.ok();
    }

    @Operation(summary = "重置管理员密码", description = "返回一次性明文密码")
    @PostMapping("/{id}/reset-password")
    public R<TenantService.ResetPwdResult> resetPassword(@PathVariable String id) {
        return R.ok(tenantService.resetPassword(id));
    }

    @Operation(summary = "直接调整成交价", description = "仅高级角色可用；只改该租户，不动标准价")
    @PutMapping("/{id}/price")
    public R<Void> setPrice(@PathVariable String id, @Valid @RequestBody PriceReq req) {
        tenantService.setPrice(id, req);
        return R.ok();
    }
}
