package com.dreamgathererservice.dreamgathererserviceplatformbackage.util;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.entity.LoginAudit;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.entity.OperationLog;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.mapper.LoginAuditMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.mapper.OperationLogMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

/** 统一写操作日志与登录审计 */
@Component
@RequiredArgsConstructor
public class LogHelper {
    private final OperationLogMapper operationLogMapper;
    private final LoginAuditMapper loginAuditMapper;

    public void operation(String action, String target, String detail) {
        LoginUser user = LoginUser.current();
        OperationLog log = new OperationLog();
        log.setEventTime(LocalDateTime.now());
        log.setActor(user == null ? "system" : user.getAccount());
        log.setActorRole(user == null ? "system" : user.getRole());
        log.setAction(action);
        log.setTarget(target);
        log.setDetail(detail);
        operationLogMapper.insert(log);
    }

    public void login(String account, boolean success, String ip, String device, String entry) {
        LoginAudit audit = new LoginAudit();
        audit.setAccount(account);
        audit.setLoginTime(LocalDateTime.now());
        audit.setIp(ip == null ? "-" : ip);
        audit.setDevice(device == null ? "-" : device);
        audit.setResult(success ? "success" : "fail");
        audit.setRisk(success ? "low" : "medium");
        audit.setEntry(entry == null ? "控制台" : entry);
        loginAuditMapper.insert(audit);
    }
}
