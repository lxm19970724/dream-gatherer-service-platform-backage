package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.vo;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformRole;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.entity.PlatformUser;
import lombok.Data;
import java.time.format.DateTimeFormatter;

@Data
public class PlatformUserVO {
    private Long id;
    private String account;
    private String name;
    private String role;
    private String roleLabel;
    private String status;
    private String createdBy;
    private String createdAt;
    private String lastLogin;

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static PlatformUserVO of(PlatformUser u) {
        PlatformUserVO vo = new PlatformUserVO();
        vo.setId(u.getId());
        vo.setAccount(u.getAccount());
        vo.setName(u.getName());
        vo.setRole(u.getRole());
        vo.setRoleLabel(PlatformRole.of(u.getRole()).getLabel());
        vo.setStatus(u.getStatus());
        vo.setCreatedBy(u.getCreatedBy());
        vo.setCreatedAt(u.getCreatedAt() == null ? null : u.getCreatedAt().format(DF));
        vo.setLastLogin(u.getLastLogin() == null ? "—" : u.getLastLogin().format(DF));
        return vo;
    }
}
