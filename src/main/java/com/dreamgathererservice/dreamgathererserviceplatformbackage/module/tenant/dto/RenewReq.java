package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RenewReq {
    @NotNull(message = "续费时长不能为空")
    @Min(value = 6, message = "时长至少 6 个月")
    private Integer months;
}
