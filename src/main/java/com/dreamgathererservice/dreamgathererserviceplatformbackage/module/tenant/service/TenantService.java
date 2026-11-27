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
import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType;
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

    /** 时长单位归一：day / month，空值按 month 兼容历史数据 */
    static String unit(String raw) {
        return "day".equalsIgnoreCase(raw) ? "day" : "month";
    }

    /** 按单位推进到期日：day=按天，month=按月 */
    static LocalDate plusTerm(LocalDate base, int value, String rawUnit) {
        return "day".equals(unit(rawUnit)) ? base.plusDays(value) : base.plusMonths(value);
    }

    /** 时长展示文案：3 天 / 12 个月 */
    static String termLabel(int value, String rawUnit) {
        return value + ("day".equals(unit(rawUnit)) ? " 天" : " 个月");
    }

    /** 按年费与时长折算金额：天=price×天数/365，月=price×月数/12 */
    static int termAmount(int yearlyPrice, int value, String rawUnit) {
        return (int) Math.round("day".equals(unit(rawUnit))
                ? yearlyPrice * value / 365.0
                : yearlyPrice * value / 12.0);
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

        String familyName = req.getName().trim();
        String account = nextAccount(familyName);
        String id = "T" + String.format("%06d", System.currentTimeMillis() % 1_000_000);
        String rawPwd = passwordGenerator.randomPlain();

        Tenant t = new Tenant();
        t.setId(id);
        t.setName(familyName);
        t.setFamilyCode(req.getFamilyCode() == null ? "" : req.getFamilyCode().trim());
        t.setLocation(req.getLocation() == null ? "" : req.getLocation().trim());
        t.setAvatar(req.getAvatar() == null || req.getAvatar().isBlank() ? "league" : req.getAvatar());
        t.setLevel(1);
        t.setLeader("—");
        t.setCap(100);
        t.setFounded(LocalDate.now());
        t.setCreatedAt(LocalDateTime.now());
        String addUnit = unit(req.getTermUnit());
        t.setExpireAt(plusTerm(LocalDate.now(), req.getMonths(), addUnit));
        t.setStatus("active");
        t.setDealPrice(pending ? standard : requested);
        t.setTermMonths(req.getMonths());
        t.setTermUnit(addUnit);
        t.setPriceNote(pending ? "优惠价申请审批中" : negotiated ? "销售约定成交价" : "标准价");
        t.setPriceUpdatedAt(LocalDateTime.now());
        t.setPriceUpdatedBy(pending ? "—" : cur == null ? "system" : cur.getAccount());
        tenantMapper.insert(t);

        TenantAdmin admin = new TenantAdmin();
        admin.setTenantId(id);
        admin.setAccount(account);
        // 分发账号显示名直接使用家族名称，便于家族端从登录信息展示
        admin.setName(familyName);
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
        String renewUnit = unit(req.getTermUnit());
        t.setExpireAt(plusTerm(t.getExpireAt(), req.getMonths(), renewUnit));
        t.setTermMonths(req.getMonths());
        t.setTermUnit(renewUnit);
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
        r.setTermUnit(renewUnit);
        r.setAmount(termAmount(t.getDealPrice(), req.getMonths(), renewUnit));
        r.setPaymentDate(LocalDate.now());
        r.setExpireAt(t.getExpireAt());
        r.setMethod("对公转账");
        r.setOperator(LoginUser.current() == null ? "system" : LoginUser.current().getAccount());
        renewalMapper.insert(r);
        logHelper.operation("租户续费", t.getName(), "续费 " + termLabel(req.getMonths(), renewUnit) + "，延长至 " + t.getExpireAt());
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
        String priceUnit = unit(req.getTermUnit());
        t.setDealPrice(req.getPrice());
        t.setTermMonths(req.getMonths());
        t.setTermUnit(priceUnit);
        t.setPriceNote(req.getNote() == null || req.getNote().isBlank() ? "销售约定成交价" : req.getNote().trim());
        t.setPriceUpdatedAt(LocalDateTime.now());
        t.setPriceUpdatedBy(LoginUser.current() == null ? "system" : LoginUser.current().getAccount());
        tenantMapper.updateById(t);
        logHelper.operation("直接调整租户成交价", t.getName(),
                old + " → " + req.getPrice() + " 元/年（" + termLabel(req.getMonths(), priceUnit) + "）");
    }

    /** 家族名称全拼生成分发账号：<全拼>@jumengzhe，重名自动追加 2、3…（如 xiangtingxiaoxiangyuxuan@jumengzhe） */
    private String nextAccount(String familyName) {
        String pinyin = toPinyin(familyName);
        if (pinyin.isEmpty()) pinyin = "family";
        // 账号列 VARCHAR(64)，留足 @jumengzhe 与序号的空间
        if (pinyin.length() > 40) pinyin = pinyin.substring(0, 40);
        String base = pinyin + "@jumengzhe";
        String candidate = base;
        int i = 2;
        while (adminMapper.selectCount(
                Wrappers.lambdaQuery(TenantAdmin.class).eq(TenantAdmin::getAccount, candidate)) > 0) {
            String suffix = i + "@jumengzhe";
            candidate = pinyin.substring(0, Math.min(pinyin.length(), 64 - suffix.length())) + suffix;
            i++;
        }
        return candidate;
    }

    /** 中文转全拼小写；非中文保留字母数字，其余（·、空格、标点）忽略 */
    private static String toPinyin(String text) {
        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();
        format.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        format.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        format.setVCharType(HanyuPinyinVCharType.WITH_V);
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetterOrDigit(c) && c < 128) {
                sb.append(Character.toLowerCase(c));
                continue;
            }
            try {
                String[] pys = PinyinHelper.toHanyuPinyinStringArray(c, format);
                if (pys != null && pys.length > 0) sb.append(pys[0]);
            } catch (Exception ignored) {
                // 非汉字（emoji / 特殊符号）忽略，不影响账号生成
            }
        }
        return sb.toString();
    }

    /** 小工具类：判断角色是否可直接改价（避免循环依赖，直接读枚举） */
    private static class PlatformRoleAllows {
        static boolean editPrice(String role) {
            return "super".equalsIgnoreCase(role) || "senior".equalsIgnoreCase(role);
        }
    }
}
