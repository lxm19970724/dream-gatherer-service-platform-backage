package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("platform_plan")
public class PlatformPlan {
    private Integer id;
    private String name;
    @TableField("standard_price")
    private Integer standardPrice;
    @TableField("updated_by")
    private String updatedBy;
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
