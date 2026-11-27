package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.scheduler;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity.Tenant;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity.TenantAdmin;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.mapper.TenantAdminMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.mapper.TenantMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.LogHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 订阅到期自动锁定：每天 02:00 扫描 status=active 且 expire_at < 今天 的租户，
 * 置为 expired 并停用对应租户管理员账号，同时写审计日志。
 * 家族端每次请求会实时复核本库真值（platform.subscription-check=true），锁定立即生效。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionExpiryScheduler {
    private final TenantMapper tenantMapper;
    private final TenantAdminMapper adminMapper;
    private final LogHelper logHelper;

    @Scheduled(cron = "${subscription.expiry-cron:0 0 2 * * *}")
    @Transactional
    public int lockExpiredTenants() {
        List<Tenant> expired = tenantMapper.selectList(
                Wrappers.lambdaQuery(Tenant.class)
                        .eq(Tenant::getStatus, "active")
                        .isNotNull(Tenant::getExpireAt)
                        .lt(Tenant::getExpireAt, LocalDate.now()));
        int locked = 0;
        for (Tenant t : expired) {
            t.setStatus("expired");
            tenantMapper.updateById(t);

            List<TenantAdmin> admins = adminMapper.selectList(
                    Wrappers.lambdaQuery(TenantAdmin.class).eq(TenantAdmin::getTenantId, t.getId()));
            for (TenantAdmin admin : admins) {
                if ("active".equals(admin.getStatus())) {
                    admin.setStatus("disabled");
                    adminMapper.updateById(admin);
                }
            }
            logHelper.operation("订阅到期自动锁定", t.getName(),
                    "到期日 " + t.getExpireAt() + "，已停用 " + admins.size() + " 个管理员账号");
            locked++;
        }
        if (locked > 0) log.info("订阅到期自动锁定完成，本次锁定 {} 个租户", locked);
        return locked;
    }
}
