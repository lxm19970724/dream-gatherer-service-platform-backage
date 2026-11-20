package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.vo;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.entity.PlatformPlan;
import lombok.Data;

@Data
public class PlanVO {
    private String name;
    private Integer standardPrice;
    private String updatedBy;

    public static PlanVO of(PlatformPlan p) {
        PlanVO vo = new PlanVO();
        vo.setName(p.getName());
        vo.setStandardPrice(p.getStandardPrice());
        vo.setUpdatedBy(p.getUpdatedBy());
        return vo;
    }
}
