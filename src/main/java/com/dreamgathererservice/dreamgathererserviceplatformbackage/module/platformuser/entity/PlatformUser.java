package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("platform_user")
public class PlatformUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String account;
    private String name;
    @TableField("password_hash")
    private String passwordHash;
    private String role;
    private String status;
    @TableField("created_by")
    private String createdBy;
    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    @TableField("last_login")
    private LocalDateTime lastLogin;
}
