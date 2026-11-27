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
    /** 家族编号：新建租户时录入，作为家族端 shortName 快照 */
    private String familyCode;
    /** 家族所在地：省 / 市 / 区（新建租户时三级选择） */
    private String location;
    /** 家族头像：预设 ID 或上传图片的 data:image/...;base64 值 */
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
    /** 时长单位：day/month，默认 month */
    @TableField("term_unit")
    private String termUnit;
    @TableField("price_note")
    private String priceNote;
    @TableField("price_updated_at")
    private LocalDateTime priceUpdatedAt;
    @TableField("price_updated_by")
    private String priceUpdatedBy;
}
