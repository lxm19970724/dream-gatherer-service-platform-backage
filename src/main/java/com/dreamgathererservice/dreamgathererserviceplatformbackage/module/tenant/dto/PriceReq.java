package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 直接调整某租户成交价（senior/super） */
@Data
public class PriceReq {
    @NotNull(message = "时长不能为空")
    @Min(value = 1, message = "时长至少为 1")
    private Integer months;
    /** 时长单位：day（天）/ month（月），默认 month */
    private String termUnit;
    @NotNull(message = "成交价不能为空")
    @Min(value = 1, message = "成交价必须大于 0")
    private Integer price;
    private String note;
}
