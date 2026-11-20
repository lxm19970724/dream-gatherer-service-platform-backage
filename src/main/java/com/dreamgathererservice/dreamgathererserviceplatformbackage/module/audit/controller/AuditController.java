package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.controller;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PageResult;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.R;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.entity.LoginAudit;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.entity.OperationLog;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "08-审计日志", description = "登录审计 + 平台操作日志")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuditController {
    private final AuditService auditService;

    @Operation(summary = "登录审计", description = "谁、何时、从哪个 IP/设备登录，成功或失败")
    @GetMapping("/login-audits")
    public R<PageResult<LoginAudit>> loginAudits(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String result,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(auditService.loginAudits(keyword, result, page, size));
    }

    @Operation(summary = "操作日志", description = "谁改了什么：新增租户、审批、调价等写操作")
    @GetMapping("/operation-logs")
    public R<PageResult<OperationLog>> operationLogs(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(auditService.operationLogs(keyword, page, size));
    }
}
