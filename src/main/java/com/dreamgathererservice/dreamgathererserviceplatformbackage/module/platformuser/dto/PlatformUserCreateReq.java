package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PlatformUserCreateReq {
    @NotBlank(message = "姓名不能为空")
    private String name;
    /** senior / basic，只允许创建这两种 */
    private String role;
}
