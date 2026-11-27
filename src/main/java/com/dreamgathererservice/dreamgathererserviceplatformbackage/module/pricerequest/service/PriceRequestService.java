package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.BusinessException;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformAction;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.dto.PriceRequestReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.entity.PriceRequest;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.mapper.PriceRequestMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity.Tenant;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.mapper.TenantMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.vo.PriceRequestVO;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.LoginUser;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.RequireAction;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.LogHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PriceRequestService {
    private final PriceRequestMapper requestMapper;
    private final TenantMapper tenantMapper;
    private final LogHelper logHelper;

    public List<PriceRequestVO> list(String status) {
        return requestMapper.selectList(Wrappers.lambdaQuery(PriceRequest.class)
                        .eq(status != null && !status.isBlank(), PriceRequest::getStatus, status)
                        .orderByDesc(PriceRequest::getSubmittedAt))
                .stream().map(PriceRequestVO::of).toList();
    }

    @RequireAction(PlatformAction.REQUEST_PRICE)
    @Transactional
    public void submit(PriceRequestReq req) {
        Tenant t = tenantMapper.selectById(req.getTenantId());
        if (t == null) throw new BusinessException("租户不存在");
        LoginUser cur = LoginUser.current();
        PriceRequest pr = new PriceRequest();
        pr.setId("PR" + String.format("%04d", requestMapper.selectCount(null) + 1));
        pr.setTenantId(t.getId());
        pr.setTenantName(t.getName());
        pr.setApplicant(cur == null ? "system" : cur.getAccount());
        pr.setApplicantName(cur == null ? "" : cur.getName());
        pr.setMonths(req.getMonths());
        pr.setTermUnit("day".equalsIgnoreCase(req.getTermUnit()) ? "day" : "month");
        pr.setCurrentPrice(t.getDealPrice());
        pr.setRequestedPrice(req.getRequestedPrice());
        pr.setReason(req.getReason() == null ? "" : req.getReason().trim());
        pr.setStatus("pending");
        pr.setSubmittedAt(LocalDateTime.now());
        requestMapper.insert(pr);
        logHelper.operation("申请租户优惠价", t.getName(),
                t.getDealPrice() + " → " + req.getRequestedPrice() + " 元/年，待审批");
    }

    /** 审批通过只改该租户成交价，标准价与其他租户完全不变 */
    @RequireAction(PlatformAction.APPROVE_PRICE)
    @Transactional
    public void review(String id, boolean approved) {
        PriceRequest pr = requestMapper.selectById(id);
        if (pr == null || !"pending".equals(pr.getStatus())) {
            throw new BusinessException("申请不存在或已处理");
        }
        LoginUser cur = LoginUser.current();
        String account = cur == null ? "system" : cur.getAccount();
        pr.setStatus(approved ? "approved" : "rejected");
        pr.setReviewer(account);
        pr.setReviewedAt(LocalDateTime.now());
        requestMapper.updateById(pr);

        if (approved) {
            Tenant t = tenantMapper.selectById(pr.getTenantId());
            if (t != null) {
                t.setDealPrice(pr.getRequestedPrice());
                t.setTermMonths(pr.getMonths());
                t.setTermUnit("day".equalsIgnoreCase(pr.getTermUnit()) ? "day" : "month");
                t.setPriceNote(pr.getReason() == null || pr.getReason().isBlank() ? "审批通过的约定成交价" : pr.getReason());
                t.setPriceUpdatedAt(LocalDateTime.now());
                t.setPriceUpdatedBy(account);
                tenantMapper.updateById(t);
            }
        }
        String termText = pr.getMonths() + ("day".equalsIgnoreCase(pr.getTermUnit()) ? " 天" : " 个月");
        logHelper.operation(approved ? "审批通过租户成交价" : "驳回租户改价申请", pr.getTenantName(),
                pr.getCurrentPrice() + " → " + pr.getRequestedPrice() + " 元/年（" + termText + "）");
    }
}
