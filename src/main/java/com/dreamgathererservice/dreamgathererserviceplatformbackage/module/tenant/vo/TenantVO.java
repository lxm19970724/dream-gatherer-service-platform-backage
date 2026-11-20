package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.vo;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity.Tenant;
import lombok.Data;
import java.time.format.DateTimeFormatter;

@Data
public class TenantVO {
    private String id;
    private String name;
    private String shortName;
    private String avatar;
    private String expireAt;
    private String status;
    private Integer dealPrice;
    private Integer termMonths;
    private String priceNote;
    private String adminAccount;
    private String adminName;

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static TenantVO of(Tenant t, String adminAccount, String adminName) {
        TenantVO vo = new TenantVO();
        vo.setId(t.getId());
        vo.setName(t.getName());
        vo.setShortName(t.getShortName());
        vo.setAvatar(t.getAvatar());
        vo.setExpireAt(t.getExpireAt() == null ? null : t.getExpireAt().format(DF));
        vo.setStatus(t.getStatus());
        vo.setDealPrice(t.getDealPrice());
        vo.setTermMonths(t.getTermMonths());
        vo.setPriceNote(t.getPriceNote());
        vo.setAdminAccount(adminAccount);
        vo.setAdminName(adminName);
        return vo;
    }
}
