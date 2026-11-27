package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.BusinessException;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformAction;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformRole;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.dto.PlatformUserCreateReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.entity.PlatformUser;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.mapper.PlatformUserMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.platformuser.vo.PlatformUserVO;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.LoginUser;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.RequireAction;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.TokenUtil;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.LogHelper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.PasswordGenerator;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlatformUserService {
    private final PlatformUserMapper userMapper;
    private final PasswordGenerator passwordGenerator;
    private final LogHelper logHelper;
    private final TokenUtil tokenUtil;

    public List<PlatformUserVO> list() {
        return userMapper.selectList(Wrappers.lambdaQuery(PlatformUser.class).orderByAsc(PlatformUser::getId))
                .stream().map(PlatformUserVO::of).toList();
    }

    @Data
    public static class CreateResult {
        private PlatformUserVO user;
        private String password;
    }

    /** 仅初始管理员可创建，且只能创建 senior/basic，不能创建 super */
    @RequireAction(PlatformAction.MANAGE_USERS)
    @Transactional
    public CreateResult add(PlatformUserCreateReq req) {
        String role = "senior".equalsIgnoreCase(req.getRole()) ? "senior" : "basic";
        int i = 1;
        while (userMapper.selectCount(
                Wrappers.lambdaQuery(PlatformUser.class).eq(PlatformUser::getAccount, "user" + i + "@xingyuan")) > 0) {
            i++;
        }
        String account = "user" + i + "@xingyuan";
        String raw = passwordGenerator.randomPlain();
        LoginUser cur = LoginUser.current();

        PlatformUser u = new PlatformUser();
        u.setAccount(account);
        u.setName(req.getName().trim());
        u.setPasswordHash(passwordGenerator.hash(raw));
        u.setRole(role);
        u.setStatus("active");
        u.setCreatedBy(cur == null ? "system" : cur.getAccount());
        u.setCreatedAt(LocalDateTime.now());
        userMapper.insert(u);

        logHelper.operation("新增平台账号", account, "角色：" + PlatformRole.of(role).getLabel());
        CreateResult result = new CreateResult();
        result.setUser(PlatformUserVO.of(u));
        result.setPassword(raw);
        return result;
    }

    @RequireAction(PlatformAction.MANAGE_USERS)
    @Transactional
    public void toggle(Long id) {
        PlatformUser u = userMapper.selectById(id);
        if (u == null) throw new BusinessException("账号不存在");
        u.setStatus("active".equals(u.getStatus()) ? "disabled" : "active");
        userMapper.updateById(u);
        // 停用时立即失效该账号所有已签发 token
        if ("disabled".equals(u.getStatus())) tokenUtil.bump(u.getAccount());
        logHelper.operation("active".equals(u.getStatus()) ? "启用平台账号" : "停用平台账号", u.getAccount(), u.getName());
    }

    @Data
    public static class ResetPwdResult {
        private String account;
        private String password;
    }

    @RequireAction(PlatformAction.MANAGE_USERS)
    @Transactional
    public ResetPwdResult resetPassword(Long id) {
        PlatformUser u = userMapper.selectById(id);
        if (u == null) throw new BusinessException("账号不存在");
        String raw = passwordGenerator.randomPlain();
        u.setPasswordHash(passwordGenerator.hash(raw));
        userMapper.updateById(u);
        // 重置密码后立即失效该账号所有旧 token
        tokenUtil.bump(u.getAccount());
        logHelper.operation("重置平台账号密码", u.getAccount(), u.getName());
        ResetPwdResult result = new ResetPwdResult();
        result.setAccount(u.getAccount());
        result.setPassword(raw);
        return result;
    }
}
