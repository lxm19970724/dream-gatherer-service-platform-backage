package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("price_request")
public class PriceRequest {
    @TableId(type = IdType.INPUT)
    private String id;
    @TableField("tenant_id")
    private String tenantId;
    @TableField("tenant_name")
    private String tenantName;
    private String applicant;
    @TableField("applicant_name")
    private String applicantName;
    private Integer months;
    @TableField("term_unit")
    private String termUnit;
    @TableField("current_price")
    private Integer currentPrice;
    @TableField("requested_price")
    private Integer requestedPrice;
    private String reason;
    private String status;
    @TableField("submitted_at")
    private LocalDateTime submittedAt;
    private String reviewer;
    @TableField("reviewed_at")
    private LocalDateTime reviewedAt;
}
