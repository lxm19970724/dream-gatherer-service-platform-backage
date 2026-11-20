package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("tenant")
public class Tenant {
    @TableId(type = IdType.INPUT)
    private String id;
    private String name;
    @TableField("short_name")
    private String shortName;
    private String avatar;
    private Integer level;
    private String leader;
    private Integer cap;
    private LocalDate founded;
    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("expire_at")
    private LocalDate expireAt;
    private String status;
    @TableField("deal_price")
    private Integer dealPrice;
    @TableField("term_months")
    private Integer termMonths;
    @TableField("price_note")
    private String priceNote;
    @TableField("price_updated_at")
    private LocalDateTime priceUpdatedAt;
    @TableField("price_updated_by")
    private String priceUpdatedBy;
}
