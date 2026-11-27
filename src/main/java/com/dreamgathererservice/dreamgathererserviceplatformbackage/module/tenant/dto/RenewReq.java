package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RenewReq {
    @NotNull(message = "续费时长不能为空")
    @Min(value = 1, message = "时长至少为 1")
    private Integer months;
    /** 时长单位：day（天）/ month（月），默认 month */
    private String termUnit;
}
