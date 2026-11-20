package com.dreamgathererservice.dreamgathererserviceplatformbackage.security;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.BusinessException;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformAction;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformRole;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

/** AOP 切面：方法执行前校验 @RequireAction 声明的动作权限 */
@Aspect
@Component
public class ActionPermissionHandler {

    @Before("@annotation(com.dreamgathererservice.dreamgathererserviceplatformbackage.security.RequireAction)")
    public void check(JoinPoint joinPoint) {
        MethodSignature sig = (MethodSignature) joinPoint.getSignature();
        RequireAction annotation = sig.getMethod().getAnnotation(RequireAction.class);
        if (annotation == null) return;

        LoginUser user = LoginUser.current();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        PlatformRole role = PlatformRole.of(user.getRole());
        PlatformAction action = annotation.value();
        if (!role.can(action)) {
            throw new BusinessException(403, "当前角色无权执行：" + action.getLabel());
        }
    }
}
