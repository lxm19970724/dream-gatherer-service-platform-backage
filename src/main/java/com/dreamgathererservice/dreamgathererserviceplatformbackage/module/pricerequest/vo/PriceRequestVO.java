package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.vo;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.entity.PriceRequest;
import lombok.Data;
import java.time.format.DateTimeFormatter;

@Data
public class PriceRequestVO {
    private String id;
    private String tenantId;
    private String tenantName;
    private String applicantName;
    private Integer months;
    /** 时长单位 day/month */
    private String termUnit;
    private Integer currentPrice;
    private Integer requestedPrice;
    private String reason;
    private String status;
    private String submittedAt;
    private String reviewer;
    private String reviewedAt;

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static PriceRequestVO of(PriceRequest r) {
        PriceRequestVO vo = new PriceRequestVO();
        vo.setId(r.getId());
        vo.setTenantId(r.getTenantId());
        vo.setTenantName(r.getTenantName());
        vo.setApplicantName(r.getApplicantName());
        vo.setMonths(r.getMonths());
        vo.setTermUnit(r.getTermUnit());
        vo.setCurrentPrice(r.getCurrentPrice());
        vo.setRequestedPrice(r.getRequestedPrice());
        vo.setReason(r.getReason());
        vo.setStatus(r.getStatus());
        vo.setSubmittedAt(r.getSubmittedAt() == null ? null : r.getSubmittedAt().format(DF));
        vo.setReviewer(r.getReviewer());
        vo.setReviewedAt(r.getReviewedAt() == null ? null : r.getReviewedAt().format(DF));
        return vo;
    }
}
