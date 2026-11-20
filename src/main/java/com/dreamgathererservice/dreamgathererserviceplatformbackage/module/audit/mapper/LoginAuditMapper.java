package com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dreamgathererservice.dreamgathererserviceplatformbackage.module.audit.entity.LoginAudit;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LoginAuditMapper extends BaseMapper<LoginAudit> {
}
