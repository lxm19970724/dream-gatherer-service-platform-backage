package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.renewal.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("renewal_record")
public class RenewalRecord {
    @TableId(type = IdType.INPUT)
    private String id;
    @TableField("tenant_id")
    private String tenantId;
    @TableField("tenant_name")
    private String tenantName;
    private Integer months;
    @TableField("term_unit")
    private String termUnit;
    private Integer amount;
    @TableField("payment_date")
    private LocalDate paymentDate;
    @TableField("expire_at")
    private LocalDate expireAt;
    private String method;
    private String operator;
}
