package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 提交租户优惠价申请 */
@Data
public class PriceRequestReq {
    @NotBlank(message = "租户不能为空")
    private String tenantId;
    @NotNull(message = "时长不能为空")
    @Min(value = 6, message = "时长至少 6 个月")
    private Integer months;
    @NotNull(message = "申请价格不能为空")
    @Min(value = 1, message = "价格必须大于 0")
    private Integer requestedPrice;
    private String reason;
}
