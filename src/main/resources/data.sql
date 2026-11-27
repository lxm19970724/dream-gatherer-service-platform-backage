USE dream_gatherer_service_platform;

INSERT INTO platform_plan (id,name,standard_price,updated_by,updated_at)
VALUES (1,'星渊标准版',6800,'dev@xingyuan',NOW());

INSERT INTO platform_user (account,name,password_hash,role,status,created_by,created_at,last_login) VALUES
('dev@xingyuan','初始管理员','{noop}Xy@2026#admin','super','active','系统',NOW(),NOW()),
('ops@xingyuan','运维·陈工','{noop}Xy@2026#senior','senior','active','dev@xingyuan',NOW(),NOW()),
('sales@xingyuan','销售·小林','{noop}Xy@2026#basic','basic','active','dev@xingyuan',NOW(),NOW());

INSERT INTO tenant (id,name,family_code,location,avatar,level,leader,cap,founded,created_at,expire_at,status,deal_price,term_months,term_unit,price_note,price_updated_at,price_updated_by) VALUES
('T000001','箱庭·潇湘雨轩','XT-XY','上海市/上海市/浦东新区','league',6,'烟火',100,'2021-10-11',NOW(),DATE_ADD(CURDATE(),INTERVAL 1 YEAR),'active',6800,12,'month','标准价',NOW(),'dev@xingyuan'),
('T000002','星渊·长夜未央','XY-CY','广东省/深圳市/南山区','runner-up',6,'南國战神',100,'2021-10-11',NOW(),DATE_ADD(CURDATE(),INTERVAL 20 DAY),'expiring',6800,12,'month','标准价',NOW(),'dev@xingyuan'),
('T000003','流光· Until Dawn','LG-UD','浙江省/杭州市/西湖区','champion',6,'浅蓝',100,'2021-10-11',NOW(),DATE_ADD(CURDATE(),INTERVAL 3 YEAR),'active',5600,36,'month','三年长约优惠（销售谈判）',NOW(),'ops@xingyuan');

INSERT INTO tenant_admin (tenant_id,account,name,password_hash,status,issuer,created_at) VALUES
('T000001','admin1@xingyuan','潇湘雨轩管理员','{noop}Xy@2026#t001','active','星渊服务平台',NOW()),
('T000002','admin_longnight','长夜管理员','{noop}Xy@2026#t002','active','星渊服务平台',NOW()),
('T000003','admin_untildawn','流光管理员','{noop}Xy@2026#t003','active','星渊服务平台',NOW());

INSERT INTO operation_log (event_time,actor,actor_role,action,target,detail) VALUES
(NOW(),'ops@xingyuan','senior','审批租户成交价','流光· Until Dawn','三年长约按 5,600 元/年成交，标准价不变');

INSERT INTO login_audit (account,login_time,ip,device,result,risk,entry) VALUES
('dev@xingyuan',NOW(),'192.168.1.20','Chrome/Windows','success','low','控制台'),
('sales@xingyuan',NOW(),'192.168.1.31','Edge/Windows','fail','medium','控制台');
