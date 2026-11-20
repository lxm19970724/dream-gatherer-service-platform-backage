package com.dreamgathererservice.dreamgathererserviceplatformbackage.security;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformAction;
import java.lang.annotation.*;

/** 标在 Controller / Service 方法上，声明执行该方法需要的动作权限 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireAction {
    PlatformAction value();
}
