package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TenantCreateReq {
    @NotBlank(message = "家族名称不能为空")
    private String name;
    /** 家族编号：新建租户时录入（可选） */
    private String familyCode;
    /** 家族所在地：省 / 市 / 区，用 / 分隔 */
    @NotBlank(message = "所在地不能为空")
    private String location;
    @NotNull(message = "服务时长不能为空")
    @Min(value = 1, message = "时长至少为 1")
    private Integer months;
    /** 时长单位：day（天）/ month（月），默认 month */
    private String termUnit;
    /** 约定成交年费；不传则按标准价 */
    private Integer dealPrice;
    /** 家族头像：预设 ID 或 data:image/...;base64,...；不传则用默认 */
    private String avatar;
}
