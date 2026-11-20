package com.dreamgathererservice.dreamgathererserviceplatformbackage.common;

import java.util.EnumSet;
import java.util.Set;

/**
 * 平台角色：super 初始管理员 / senior 高级运维 / basic 基础销售运维。
 * 权限矩阵写死在枚举里，不需要 role/permission 数据库表。
 */
public enum PlatformRole {
    SUPER("初始管理员"),
    SENIOR("高级运维"),
    BASIC("基础销售/运维");

    private final String label;

    PlatformRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** 数据库里存的是小写 code */
    public String code() {
        return name().toLowerCase();
    }

    public static PlatformRole of(String value) {
        if (value == null) return BASIC;
        return switch (value.toLowerCase()) {
            case "super" -> SUPER;
            case "senior" -> SENIOR;
            default -> BASIC;
        };
    }

    public Set<PlatformAction> actions() {
        return switch (this) {
            case SUPER -> EnumSet.allOf(PlatformAction.class);
            case SENIOR -> EnumSet.of(
                    PlatformAction.RESET_PASSWORD, PlatformAction.CREATE_TENANT,
                    PlatformAction.REQUEST_PRICE, PlatformAction.APPROVE_PRICE,
                    PlatformAction.EDIT_PRICE);
            case BASIC -> EnumSet.of(
                    PlatformAction.RESET_PASSWORD, PlatformAction.CREATE_TENANT,
                    PlatformAction.REQUEST_PRICE);
        };
    }

    public boolean can(PlatformAction action) {
        return actions().contains(action);
    }
}
