package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.vo;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformAction;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
public class MeVO {
    private String account;
    private String name;
    private String role;
    private String roleLabel;
    /** 当前角色可执行的动作 code 列表，前端据此渲染按钮 */
    private List<String> actions;

    public MeVO(String account, String name, String role, String roleLabel, Set<PlatformAction> actionSet) {
        this.account = account;
        this.name = name;
        this.role = role;
        this.roleLabel = roleLabel;
        this.actions = actionSet.stream().map(PlatformAction::name).toList();
    }
}
