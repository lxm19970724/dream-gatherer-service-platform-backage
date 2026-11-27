CREATE DATABASE IF NOT EXISTS dream_gatherer_service_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE dream_gatherer_service_platform;

CREATE TABLE IF NOT EXISTS platform_user (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  account VARCHAR(64) NOT NULL COMMENT '登录账号',
  name VARCHAR(50) NOT NULL,
  password_hash VARCHAR(120) NOT NULL COMMENT 'DelegatingPasswordEncoder 值：{noop}xxx 演示 / {bcrypt}xxx 正式',
  role VARCHAR(16) NOT NULL COMMENT 'super/senior/basic',
  status VARCHAR(16) NOT NULL DEFAULT 'active',
  created_by VARCHAR(64) NOT NULL DEFAULT '系统',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  last_login DATETIME NULL,
  PRIMARY KEY (id), UNIQUE KEY uk_pu_account (account)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台维护人员账号';

CREATE TABLE IF NOT EXISTS platform_plan (
  id TINYINT UNSIGNED NOT NULL,
  name VARCHAR(50) NOT NULL,
  standard_price INT UNSIGNED NOT NULL COMMENT '全平台唯一标准价 元/年，无修改接口',
  updated_by VARCHAR(64) NOT NULL,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='唯一套餐标准价（固定一行 id=1）';

CREATE TABLE IF NOT EXISTS tenant (
  id VARCHAR(32) NOT NULL COMMENT '业务号 T000001',
  name VARCHAR(100) NOT NULL,
  family_code VARCHAR(64) NOT NULL DEFAULT '' COMMENT '家族编号',
  location VARCHAR(200) NOT NULL DEFAULT '' COMMENT '家族所在地：省/市/区',
  avatar MEDIUMTEXT NOT NULL COMMENT '家族头像：预设ID 或 data:image/...;base64 图片',
  level SMALLINT NOT NULL DEFAULT 1, leader VARCHAR(50) NOT NULL DEFAULT '—',
  cap INT NOT NULL DEFAULT 0, founded DATE NULL,
  created_at DATETIME NOT NULL, expire_at DATE NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'active' COMMENT 'active/expiring/expired/locked',
  deal_price INT UNSIGNED NOT NULL COMMENT '该租户成交年费，一单一价',
  term_months SMALLINT UNSIGNED NOT NULL COMMENT '时长数值（配合 term_unit）',
  term_unit VARCHAR(8) NOT NULL DEFAULT 'month' COMMENT '时长单位 day/month',
  price_note VARCHAR(200) NOT NULL DEFAULT '',
  price_updated_at DATETIME NULL, price_updated_by VARCHAR(64) NULL,
  PRIMARY KEY (id), KEY idx_t_status (status), KEY idx_t_expire (expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户（分发主体）';

CREATE TABLE IF NOT EXISTS tenant_admin (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  tenant_id VARCHAR(32) NOT NULL, account VARCHAR(64) NOT NULL, name VARCHAR(50) NOT NULL,
  password_hash VARCHAR(120) NOT NULL, status VARCHAR(16) NOT NULL DEFAULT 'active',
  issuer VARCHAR(64) NOT NULL DEFAULT '星渊服务平台',
  created_at DATETIME NOT NULL, last_login DATETIME NULL,
  PRIMARY KEY (id), UNIQUE KEY uk_ta_account (account), UNIQUE KEY uk_ta_tenant (tenant_id),
  CONSTRAINT fk_ta_tenant FOREIGN KEY (tenant_id) REFERENCES tenant(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户管理员账号（1:1）';

CREATE TABLE IF NOT EXISTS price_request (
  id VARCHAR(32) NOT NULL COMMENT 'PR0001',
  tenant_id VARCHAR(32) NOT NULL, tenant_name VARCHAR(100) NOT NULL COMMENT '改名不影响历史快照',
  applicant VARCHAR(64) NOT NULL, applicant_name VARCHAR(50) NOT NULL,
  months SMALLINT UNSIGNED NOT NULL, term_unit VARCHAR(8) NOT NULL DEFAULT 'month', current_price INT UNSIGNED NOT NULL,
  requested_price INT UNSIGNED NOT NULL, reason VARCHAR(300) NOT NULL DEFAULT '',
  status VARCHAR(16) NOT NULL DEFAULT 'pending' COMMENT 'pending/approved/rejected',
  submitted_at DATETIME NOT NULL, reviewer VARCHAR(64) NULL, reviewed_at DATETIME NULL,
  PRIMARY KEY (id), KEY idx_pr_status (status), KEY idx_pr_tenant (tenant_id),
  CONSTRAINT fk_pr_tenant FOREIGN KEY (tenant_id) REFERENCES tenant(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户成交价申请';

CREATE TABLE IF NOT EXISTS renewal_record (
  id VARCHAR(32) NOT NULL, tenant_id VARCHAR(32) NOT NULL, tenant_name VARCHAR(100) NOT NULL,
  months SMALLINT UNSIGNED NOT NULL, term_unit VARCHAR(8) NOT NULL DEFAULT 'month', amount INT UNSIGNED NOT NULL COMMENT '成交年费×时长折算',
  payment_date DATE NOT NULL, expire_at DATE NOT NULL,
  method VARCHAR(32) NOT NULL DEFAULT '对公转账', operator VARCHAR(64) NOT NULL,
  PRIMARY KEY (id), KEY idx_rr_tenant (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='续费记录';

CREATE TABLE IF NOT EXISTS operation_log (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, event_time DATETIME NOT NULL,
  actor VARCHAR(64) NOT NULL, actor_role VARCHAR(16) NOT NULL,
  action VARCHAR(64) NOT NULL, target VARCHAR(100) NOT NULL, detail VARCHAR(500) NOT NULL DEFAULT '',
  PRIMARY KEY (id), KEY idx_ol_time (event_time), KEY idx_ol_actor (actor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台操作日志：谁改了什么';

CREATE TABLE IF NOT EXISTS login_audit (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, account VARCHAR(64) NOT NULL,
  login_time DATETIME NOT NULL, ip VARCHAR(64) NOT NULL, device VARCHAR(150) NOT NULL DEFAULT '',
  result VARCHAR(16) NOT NULL COMMENT 'success/fail', risk VARCHAR(16) NOT NULL DEFAULT 'low',
  entry VARCHAR(32) NOT NULL DEFAULT '控制台' COMMENT '控制台/开放接口',
  PRIMARY KEY (id), KEY idx_la_account_time (account, login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录审计：谁进来了';
