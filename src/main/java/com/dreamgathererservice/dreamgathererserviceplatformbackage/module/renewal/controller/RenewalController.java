package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.renewal.controller;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.R;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.renewal.entity.RenewalRecord;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.renewal.service.RenewalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Tag(name = "07-续费记录", description = "续费流水")
@RestController
@RequestMapping("/api/renewals")
@RequiredArgsConstructor
public class RenewalController {
    private final RenewalService renewalService;

    @Operation(summary = "续费记录列表", description = "按时间倒序")
    @GetMapping
    public R<List<RenewalRecord>> list() {
        return R.ok(renewalService.list());
    }
}
