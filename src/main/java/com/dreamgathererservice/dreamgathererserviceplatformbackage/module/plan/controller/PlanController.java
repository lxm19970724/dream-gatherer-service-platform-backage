package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.controller;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.R;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.service.PlanService;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.plan.vo.PlanVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "04-套餐标准价", description = "全平台唯一标准价，只读，无修改接口")
@RestController
@RequestMapping("/api/plan")
@RequiredArgsConstructor
public class PlanController {
    private final PlanService planService;

    @Operation(summary = "查看标准价", description = "固定标准价，仅供报价参考")
    @GetMapping
    public R<PlanVO> get() {
        return R.ok(planService.get());
    }
}
