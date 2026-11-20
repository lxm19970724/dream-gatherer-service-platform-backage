package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.BusinessException;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PageResult;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.PlatformAction;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.entity.PlatformPlan;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.mapper.PlanMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.entity.PriceRequest;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.mapper.PriceRequestMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.renewal.entity.RenewalRecord;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.renewal.mapper.RenewalMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto.PriceReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto.RenewReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.dto.TenantCreateReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity.Tenant;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.entity.TenantAdmin;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.mapper.TenantAdminMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.mapper.TenantMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.tenant.vo.TenantVO;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.LoginUser;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.security.RequireAction;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.LogHelper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.util.PasswordGenerator;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TenantService {
    private final TenantMapper tenantMapper;
    private final TenantAdminMapper adminMapper;
    private final PlanMapper planMapper;
    private final PriceRequestMapper priceRequestMapper;
    private final RenewalMapper renewalMapper;
    private final PasswordGenerator passwordGenerator;
    private final LogHelper logHelper;

    @Data
    public static class AddTenantResult {
        private TenantVO tenant;
        private String account;
        private String password;
        private boolean pendingRequest;
    }

    public PageResult<TenantVO> list(String keyword, String status, int page, int size) {
        IPage<Tenant> p = tenantMapper.selectPage(new Page<>(page, size),
                Wrappers.lambdaQuery(Tenant.class)
                        .like(keyword != null && !keyword.isBlank(), Tenant::getName, keyword)
                        .eq(status != null && !status.isBlank(), Tenant::getStatus, status)
                        .orderByDesc(Tenant::getCreatedAt));
        Map<String, TenantAdmin> admins = adminMapper.selectList(Wrappers.lambdaQuery(TenantAdmin.class))
                .stream().collect(Collectors.toMap(TenantAdmin::getTenantId, Function.identity(), (a, b) -> a));
        List<TenantVO> rows = p.getRecords().stream()
                .map(t -> {
                    TenantAdmin a = admins.get(t.getId());
                    return TenantVO.of(t, a == null ? null : a.getAccount(), a == null ? null : a.getName());
                }).toList();
        return new PageResult<>(rows, p.getTotal(), p.getCurrent(), p.getSize());
    }

    /** 新建租户：约定价 ≠ 标准价时，基础角色生成待审批申请，租户先按标准价开通 */
    @RequireAction(PlatformAction.CREATE_TENANT)
    @Transactional
    public AddTenantResult add(TenantCreateReq req) {
        PlatformPlan plan = planMapper.selectById(1);
        int standard = plan == null ? 6800 : plan.getStandardPrice();
        int requested = req.getDealPrice() != null && req.getDealPrice() > 0 ? req.getDealPrice() : standard;
        boolean negotiated = requested != standard;
        LoginUser cur = LoginUser.current();
        boolean privileged = cur != null && PlatformRoleAllows.editPrice(cur.getRole());
        boolean pending = negotiated && !privileged;

        String account = nextAccount();
        String id = "T" + String.format("%06d", System.currentTimeMillis() % 1_000_000);
        String rawPwd = passwordGenerator.randomPlain();

        Tenant t = new Tenant();
        t.setId(id);
        t.setName(req.getName().trim());
        t.setShortName(req.getShortName().trim());
        t.setAvatar(req.getAvatar() == null || req.getAvatar().isBlank() ? "league" : req.getAvatar());
        t.setLevel(1);
        t.setLeader("—");
        t.setCap(100);
        t.setFounded(LocalDate.now());
        t.setCreatedAt(LocalDateTime.now());
        t.setExpireAt(LocalDate.now().plusMonths(req.getMonths()));
        t.setStatus("active");
        t.setDealPrice(pending ? standard : requested);
        t.setTermMonths(req.getMonths());
        t.setPriceNote(pending ? "优惠价申请审批中" : negotiated ? "销售约定成交价" : "标准价");
        t.setPriceUpdatedAt(LocalDateTime.now());
        t.setPriceUpdatedBy(pending ? "—" : cur == null ? "system" : cur.getAccount());
        tenantMapper.insert(t);

        TenantAdmin admin = new TenantAdmin();
        admin.setTenantId(id);
        admin.setAccount(account);
        admin.setName(req.getShortName().trim() + "管理员");
        admin.setPasswordHash(passwordGenerator.hash(rawPwd));
        admin.setStatus("active");
        admin.setIssuer("聚梦者服务平台");
        admin.setCreatedAt(LocalDateTime.now());
        adminMapper.insert(admin);

        AddTenantResult result = new AddTenantResult();
        result.setAccount(account);
        result.setPassword(rawPwd);
        result.setPendingRequest(pending);

        if (pending) {
            PriceRequest pr = new PriceRequest();
            pr.setId("PR" + String.format("%04d", priceRequestMapper.selectCount(null) + 1));
            pr.setTenantId(id);
            pr.setTenantName(t.getName());
            pr.setApplicant(cur == null ? "system" : cur.getAccount());
            pr.setApplicantName(cur == null ? "" : cur.getName());
            pr.setMonths(req.getMonths());
            pr.setCurrentPrice(standard);
            pr.setRequestedPrice(requested);
            pr.setReason("新建租户时与客户约定的成交价");
            pr.setStatus("pending");
            pr.setSubmittedAt(LocalDateTime.now());
            priceRequestMapper.insert(pr);
            logHelper.operation("提交租户优惠价申请", t.getName(),
                    "标准价 " + standard + " → 申请 " + requested + " 元/年，待审批");
        } else {
            logHelper.operation("新增租户", t.getName(), "下发管理员账号 " + account);
        }
        result.setTenant(TenantVO.of(t, account, admin.getName()));
        return result;
    }

    @Transactional
    public void renew(String id, RenewReq req) {
        Tenant t = tenantMapper.selectById(id);
        if (t == null) throw new BusinessException("租户不存在");
        t.setExpireAt(t.getExpireAt().plusMonths(req.getMonths()));
        t.setTermMonths(req.getMonths());
        t.setStatus("active");
        tenantMapper.updateById(t);
        TenantAdmin admin = adminMapper.selectOne(
                Wrappers.lambdaQuery(TenantAdmin.class).eq(TenantAdmin::getTenantId, id));
        if (admin != null) {
            admin.setStatus("active");
            adminMapper.updateById(admin);
        }
        RenewalRecord r = new RenewalRecord();
        r.setId("BI" + String.format("%03d", renewalMapper.selectCount(null) + 1));
        r.setTenantId(id);
        r.setTenantName(t.getName());
        r.setMonths(req.getMonths());
        r.setAmount((int) Math.round(t.getDealPrice() * req.getMonths() / 12.0));
        r.setPaymentDate(LocalDate.now());
        r.setExpireAt(t.getExpireAt());
        r.setMethod("对公转账");
        r.setOperator(LoginUser.current() == null ? "system" : LoginUser.current().getAccount());
        renewalMapper.insert(r);
        logHelper.operation("租户续费", t.getName(), "续费 " + req.getMonths() + " 个月，延长至 " + t.getExpireAt());
    }

    @RequireAction(PlatformAction.RESET_PASSWORD)
    @Transactional
    public void toggle(String id) {
        Tenant t = tenantMapper.selectById(id);
        if (t == null) throw new BusinessException("租户不存在");
        boolean locked = !"locked".equals(t.getStatus());
        t.setStatus(locked ? "locked" : "active");
        tenantMapper.updateById(t);
        TenantAdmin admin = adminMapper.selectOne(
                Wrappers.lambdaQuery(TenantAdmin.class).eq(TenantAdmin::getTenantId, id));
        if (admin != null) {
            admin.setStatus(locked ? "disabled" : "active");
            adminMapper.updateById(admin);
        }
        logHelper.operation(locked ? "锁定租户" : "解锁租户", t.getName(), locked ? "管理员账号同步停用" : "管理员账号同步启用");
    }

    @Data
    public static class ResetPwdResult {
        private String account;
        private String password;
    }

    @RequireAction(PlatformAction.RESET_PASSWORD)
    @Transactional
    public ResetPwdResult resetPassword(String id) {
        TenantAdmin admin = adminMapper.selectOne(
                Wrappers.lambdaQuery(TenantAdmin.class).eq(TenantAdmin::getTenantId, id));
        if (admin == null) throw new BusinessException("管理员账号不存在");
        String raw = passwordGenerator.randomPlain();
        admin.setPasswordHash(passwordGenerator.hash(raw));
        adminMapper.updateById(admin);
        Tenant t = tenantMapper.selectById(id);
        logHelper.operation("重置密码", admin.getAccount(), "租户：" + (t == null ? id : t.getName()));
        ResetPwdResult result = new ResetPwdResult();
        result.setAccount(admin.getAccount());
        result.setPassword(raw);
        return result;
    }

    /** 高权限角色直接调整某租户成交价，不影响标准价与其他租户 */
    @RequireAction(PlatformAction.EDIT_PRICE)
    @Transactional
    public void setPrice(String id, PriceReq req) {
        Tenant t = tenantMapper.selectById(id);
        if (t == null) throw new BusinessException("租户不存在");
        int old = t.getDealPrice();
        t.setDealPrice(req.getPrice());
        t.setTermMonths(req.getMonths());
        t.setPriceNote(req.getNote() == null || req.getNote().isBlank() ? "销售约定成交价" : req.getNote().trim());
        t.setPriceUpdatedAt(LocalDateTime.now());
        t.setPriceUpdatedBy(LoginUser.current() == null ? "system" : LoginUser.current().getAccount());
        tenantMapper.updateById(t);
        logHelper.operation("直接调整租户成交价", t.getName(),
                old + " → " + req.getPrice() + " 元/年（" + req.getMonths() + " 个月）");
    }

    private String nextAccount() {
        int i = 1;
        while (adminMapper.selectCount(
                Wrappers.lambdaQuery(TenantAdmin.class).eq(TenantAdmin::getAccount, "admin" + i + "@jumengzhe")) > 0) {
            i++;
        }
        return "admin" + i + "@jumengzhe";
    }

    /** 小工具类：判断角色是否可直接改价（避免循环依赖，直接读枚举） */
    private static class PlatformRoleAllows {
        static boolean editPrice(String role) {
            return "super".equalsIgnoreCase(role) || "senior".equalsIgnoreCase(role);
        }
    }
}
