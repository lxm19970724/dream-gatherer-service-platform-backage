package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.service;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.BusinessException;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.entity.PlatformPlan;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.mapper.PlanMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.vo.PlanVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 标准价只读：全平台唯一套餐，故意不提供任何修改接口 */
@Service
@RequiredArgsConstructor
public class PlanService {
    private final PlanMapper planMapper;

    public PlanVO get() {
        PlatformPlan plan = planMapper.selectById(1);
        if (plan == null) throw new BusinessException("标准价未初始化");
        return PlanVO.of(plan);
    }
}
