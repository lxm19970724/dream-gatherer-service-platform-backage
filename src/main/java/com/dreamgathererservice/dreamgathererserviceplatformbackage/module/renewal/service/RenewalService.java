package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.renewal.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.renewal.entity.RenewalRecord;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.renewal.mapper.RenewalMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RenewalService {
    private final RenewalMapper renewalMapper;

    public List<RenewalRecord> list() {
        return renewalMapper.selectList(Wrappers.lambdaQuery(RenewalRecord.class)
                .orderByDesc(RenewalRecord::getPaymentDate));
    }
}
