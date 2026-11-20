package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("event_time")
    private LocalDateTime eventTime;
    private String actor;
    @TableField("actor_role")
    private String actorRole;
    private String action;
    private String target;
    private String detail;
}
