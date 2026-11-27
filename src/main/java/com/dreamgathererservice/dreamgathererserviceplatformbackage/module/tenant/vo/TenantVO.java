package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.vo;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity.Tenant;
import lombok.Data;
import java.time.format.DateTimeFormatter;

@Data
public class TenantVO {
    private String id;
    private String name;
    /** 家族编号 */
    private String familyCode;
    /** 家族所在地：省 / 市 / 区 */
    private String location;
    private String avatar;
    private String expireAt;
    private String status;
    private Integer dealPrice;
    private Integer termMonths;
    /** 时长单位 day/month */
    private String termUnit;
    private String priceNote;
    private String adminAccount;
    private String adminName;

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static TenantVO of(Tenant t, String adminAccount, String adminName) {
        TenantVO vo = new TenantVO();
        vo.setId(t.getId());
        vo.setName(t.getName());
        vo.setFamilyCode(t.getFamilyCode());
        vo.setLocation(t.getLocation());
        vo.setAvatar(t.getAvatar());
        vo.setExpireAt(t.getExpireAt() == null ? null : t.getExpireAt().format(DF));
        vo.setStatus(t.getStatus());
        vo.setDealPrice(t.getDealPrice());
        vo.setTermMonths(t.getTermMonths());
        vo.setTermUnit(t.getTermUnit());
        vo.setPriceNote(t.getPriceNote());
        vo.setAdminAccount(adminAccount);
        vo.setAdminName(adminName);
        return vo;
    }
}
