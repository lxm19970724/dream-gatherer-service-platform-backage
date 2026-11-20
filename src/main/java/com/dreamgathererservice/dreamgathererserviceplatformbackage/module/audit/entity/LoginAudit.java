package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("login_audit")
public class LoginAudit {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String account;
    @TableField("login_time")
    private LocalDateTime loginTime;
    private String ip;
    private String device;
    private String result;
    private String risk;
    private String entry;
}
