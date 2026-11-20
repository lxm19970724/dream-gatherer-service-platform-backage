package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.controller;

import com.dreamgathererservice.dreamgathererserviceplatformbackage.common.R;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.dto.PriceRequestReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.dto.ReviewReq;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.service.PriceRequestService;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.pricerequest.vo.PriceRequestVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "05-成交价申请", description = "优惠价申请与审批（一单一价）")
@RestController
@RequestMapping("/api/price-requests")
@RequiredArgsConstructor
public class PriceRequestController {
    private final PriceRequestService priceRequestService;

    @Operation(summary = "申请列表", description = "可按状态 pending/approved/rejected 筛选")
    @GetMapping
    public R<List<PriceRequestVO>> list(@RequestParam(required = false) String status) {
        return R.ok(priceRequestService.list(status));
    }

    @Operation(summary = "提交优惠价申请", description = "基础角色提交，审批通过后只改该租户成交价")
    @PostMapping
    public R<Void> submit(@Valid @RequestBody PriceRequestReq req) {
        priceRequestService.submit(req);
        return R.ok();
    }

    @Operation(summary = "审批申请", description = "仅高级角色可用；通过/驳回")
    @PostMapping("/{id}/review")
    public R<Void> review(@PathVariable String id, @Valid @RequestBody ReviewReq req) {
        priceRequestService.review(id, req.getApproved());
        return R.ok();
    }
}
