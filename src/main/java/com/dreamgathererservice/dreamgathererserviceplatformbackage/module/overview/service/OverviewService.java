package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.overview.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.entity.PlatformPlan;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.mapper.PlanMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.entity.PriceRequest;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.mapper.PriceRequestMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity.Tenant;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.mapper.TenantMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OverviewService {
    private final TenantMapper tenantMapper;
    private final PlanMapper planMapper;
    private final PriceRequestMapper priceRequestMapper;

    @Data
    public static class OverviewVO {
        private long tenantCount;
        private long activeCount;
        private long expiringCount;
        private long lockedCount;
        private Integer standardPrice;
        private long discountedCount;
        private long pendingRequests;
        private Map<String, Long> statusDistribution;
    }

    public OverviewVO get() {
        List<Tenant> tenants = tenantMapper.selectList(Wrappers.lambdaQuery(Tenant.class));
        OverviewVO vo = new OverviewVO();
        vo.setTenantCount(tenants.size());
        vo.setActiveCount(tenants.stream().filter(t -> "active".equals(t.getStatus())).count());
        vo.setExpiringCount(tenants.stream().filter(t -> "expiring".equals(t.getStatus())).count());
        vo.setLockedCount(tenants.stream().filter(t -> "locked".equals(t.getStatus())).count());
        PlatformPlan plan = planMapper.selectById(1);
        int standard = plan == null ? 0 : plan.getStandardPrice();
        vo.setStandardPrice(standard);
        vo.setDiscountedCount(tenants.stream().filter(t -> t.getDealPrice() != null && t.getDealPrice() < standard).count());
        vo.setPendingRequests(priceRequestMapper.selectCount(
                Wrappers.lambdaQuery(PriceRequest.class).eq(PriceRequest::getStatus, "pending")));

        Map<String, Long> dist = new LinkedHashMap<>();
        dist.put("active", vo.getActiveCount());
        dist.put("expiring", vo.getExpiringCount());
        dist.put("locked", vo.getLockedCount());
        vo.setStatusDistribution(dist);
        return vo;
    }
}
