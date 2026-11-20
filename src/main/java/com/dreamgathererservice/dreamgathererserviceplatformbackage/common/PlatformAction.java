package com.dreamgathererservice.dreamgathererserviceplatformbackage.common;

/** 平台动作级权限：与前端 stores/auth.ts 的 PlatformAction 一一对应 */
public enum PlatformAction {
    RESET_PASSWORD("重置密码"),
    CREATE_TENANT("新增租户"),
    REQUEST_PRICE("申请租户优惠价"),
    APPROVE_PRICE("审批租户改价申请"),
    EDIT_PRICE("直接调整租户成交价"),
    MANAGE_USERS("新增/管理平台账号");

    private final String label;

    PlatformAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
