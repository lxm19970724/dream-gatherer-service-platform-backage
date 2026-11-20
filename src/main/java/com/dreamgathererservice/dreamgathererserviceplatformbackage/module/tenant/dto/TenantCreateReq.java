package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TenantCreateReq {
    @NotBlank(message = "租户名称不能为空")
    private String name;
    @NotBlank(message = "简称不能为空")
    private String shortName;
    @NotNull(message = "服务时长不能为空")
    @Min(value = 6, message = "时长至少 6 个月")
    private Integer months;
    /** 约定成交年费；不传则按标准价 */
    private Integer dealPrice;
    /** 头像预设 ID；不传则随机 */
    private String avatar;
}
