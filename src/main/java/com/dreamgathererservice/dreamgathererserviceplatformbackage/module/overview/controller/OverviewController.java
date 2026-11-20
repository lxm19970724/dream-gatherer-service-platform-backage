package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.overview.controller;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.R;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.overview.service.OverviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "03-运营总览", description = "首页 KPI 聚合")
@RestController
@RequestMapping("/api/overview")
@RequiredArgsConstructor
public class OverviewController {
    private final OverviewService overviewService;

    @Operation(summary = "总览数据", description = "租户数、即将到期数、标准价、待审批数")
    @GetMapping
    public R<OverviewService.OverviewVO> get() {
        return R.ok(overviewService.get());
    }
}
