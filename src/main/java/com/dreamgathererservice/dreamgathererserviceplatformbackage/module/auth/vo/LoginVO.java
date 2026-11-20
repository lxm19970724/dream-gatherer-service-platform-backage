package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginVO {
    private String token;
    private String account;
    private String name;
    private String role;
}
