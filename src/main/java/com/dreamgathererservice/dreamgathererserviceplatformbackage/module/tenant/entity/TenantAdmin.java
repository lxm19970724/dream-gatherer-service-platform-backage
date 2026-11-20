package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tenant_admin")
public class TenantAdmin {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("tenant_id")
    private String tenantId;
    private String account;
    private String name;
    @TableField("password_hash")
    private String passwordHash;
    private String status;
    private String issuer;
    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("last_login")
    private LocalDateTime lastLogin;
}
