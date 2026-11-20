package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PageResult;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.entity.LoginAudit;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.entity.OperationLog;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.mapper.LoginAuditMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {
    private final LoginAuditMapper loginAuditMapper;
    private final OperationLogMapper operationLogMapper;

    public PageResult<LoginAudit> loginAudits(String keyword, String result, int page, int size) {
        IPage<LoginAudit> p = loginAuditMapper.selectPage(new Page<>(page, size),
                Wrappers.lambdaQuery(LoginAudit.class)
                        .like(keyword != null && !keyword.isBlank(), LoginAudit::getAccount, keyword)
                        .eq(result != null && !result.isBlank(), LoginAudit::getResult, result)
                        .orderByDesc(LoginAudit::getLoginTime));
        return new PageResult<>(p.getRecords(), p.getTotal(), p.getCurrent(), p.getSize());
    }

    public PageResult<OperationLog> operationLogs(String keyword, int page, int size) {
        IPage<OperationLog> p = operationLogMapper.selectPage(new Page<>(page, size),
                Wrappers.lambdaQuery(OperationLog.class)
                        .like(keyword != null && !keyword.isBlank(), OperationLog::getActor, keyword)
                        .orderByDesc(OperationLog::getEventTime));
        return new PageResult<>(p.getRecords(), p.getTotal(), p.getCurrent(), p.getSize());
    }
}
