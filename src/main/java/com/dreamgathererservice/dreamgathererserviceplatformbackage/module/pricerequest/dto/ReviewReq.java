package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewReq {
    @NotNull(message = "审批结果不能为空")
    private Boolean approved;
}
