-- 资费备案助手数据库初始化脚本
-- Tariff Filing Assistant Database Schema

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS prcreport DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE prcreport;

-- 删除已存在的表
DROP TABLE IF EXISTS tariff_filing;

-- 创建资费备案表
CREATE TABLE tariff_filing (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    business_code VARCHAR(50) NOT NULL COMMENT '业务编号',
    tariff_name VARCHAR(100) NOT NULL COMMENT '资费名称',
    tariff_type TINYINT(2) NOT NULL COMMENT '资费类型：1-套餐 2-单项业务 3-增值业务',
    standard_price DECIMAL(10,2) NOT NULL COMMENT '标准资费 (元)',
    discount_price DECIMAL(10,2) DEFAULT NULL COMMENT '优惠资费 (元)',
    billing_unit TINYINT(2) NOT NULL COMMENT '计费单位：1-元/分钟 2-元/条 3-元/MB 4-元/月 5-元/年',
    effective_date DATETIME DEFAULT NULL COMMENT '生效日期',
    expiry_date DATETIME DEFAULT NULL COMMENT '失效日期',
    user_type TINYINT(2) NOT NULL COMMENT '适用用户类型：1-个人 2-企业 3-全部',
    applicable_region VARCHAR(200) DEFAULT NULL COMMENT '适用地区',
    business_rule TEXT DEFAULT NULL COMMENT '业务规则描述',
    filing_status TINYINT(2) NOT NULL DEFAULT 0 COMMENT '备案状态：0-草稿 1-待审核 2-审核通过 3-审核拒绝 4-已发布',
    audit_comment VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    creator VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标志：0-未删除 1-已删除',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_business_code (business_code),
    KEY idx_tariff_name (tariff_name),
    KEY idx_tariff_type (tariff_type),
    KEY idx_filing_status (filing_status),
    KEY idx_user_type (user_type),
    KEY idx_create_time (create_time),
    KEY idx_effective_date (effective_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资费备案表';

-- 插入测试数据
INSERT INTO tariff_filing (business_code, tariff_name, tariff_type, standard_price, discount_price, billing_unit, effective_date, expiry_date, user_type, applicable_region, business_rule, filing_status, creator, remark) VALUES
('TF12026031600001', '5G 套餐 - 畅享版', 1, 199.00, 159.00, 4, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 3, '全国', '包含 60GB 国内流量，1000 分钟国内通话，超出后按 0.15 元/分钟计费', 4, 'admin', '5G 基础套餐'),
('TF12026031600002', '5G 套餐 - 尊享版', 1, 299.00, 239.00, 4, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 3, '全国', '包含 100GB 国内流量，2000 分钟国内通话，超出后按 0.12 元/分钟计费', 4, 'admin', '5G 高端套餐'),
('TF22026031600003', '国内短信包', 2, 10.00, 8.00, 2, '2026-02-01 00:00:00', '2026-12-31 23:59:59', 3, '全国', '100 条国内短信，当月有效，不可结转', 4, 'admin', '短信增值包'),
('TF22026031600004', '国际长途直拨', 2, 2.99, NULL, 1, '2026-01-01 00:00:00', NULL, 3, '全国', '拨打指定国家和地区，按分钟计费', 4, 'admin', '国际业务'),
('TF32026031600005', '视频会员包月', 3, 25.00, 19.90, 4, '2026-03-01 00:00:00', '2026-12-31 23:59:59', 1, '全国', '包含主流视频平台会员，自动续费，可随时取消', 4, 'admin', '增值业务'),
('TF12026031600006', '4G 套餐 - 经济版', 1, 59.00, 49.00, 4, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 3, '全国', '包含 20GB 国内流量，200 分钟国内通话', 4, 'admin', '4G 基础套餐'),
('TF12026031600007', '青少年套餐', 1, 39.00, 29.00, 4, '2026-04-01 00:00:00', '2026-12-31 23:59:59', 1, '全国', '包含 15GB 国内流量，100 分钟通话，家长控制功能', 2, 'admin', '待审核'),
('TF32026031600008', '云存储 100GB', 3, 15.00, 12.00, 4, '2026-03-01 00:00:00', '2026-12-31 23:59:59', 3, '全国', '100GB 云存储空间，支持多设备同步', 4, 'admin', '增值业务'),
('TF22026031600009', '流量加油包', 2, 20.00, 15.00, 3, '2026-03-01 00:00:00', '2026-12-31 23:59:59', 3, '全国', '5GB 国内流量，7 天有效', 4, 'admin', '流量包'),
('TF12026031600010', '企业套餐 - 标准版', 1, 399.00, 359.00, 4, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 2, '全国', '包含 200GB 流量，5000 分钟通话，企业专属客服', 1, 'admin', '待审核');

-- 创建备案操作日志表（可选）
DROP TABLE IF EXISTS filing_operation_log;

CREATE TABLE filing_operation_log (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    filing_id BIGINT(20) NOT NULL COMMENT '备案 ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型：SAVE/UPDATE/SUBMIT/AUDIT/PUBLISH/DELETE',
    operation_content TEXT DEFAULT NULL COMMENT '操作内容',
    operator VARCHAR(50) NOT NULL COMMENT '操作人',
    operate_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    ip_address VARCHAR(50) DEFAULT NULL COMMENT 'IP 地址',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_filing_id (filing_id),
    KEY idx_operation_type (operation_type),
    KEY idx_operate_time (operate_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备案操作日志表';

-- 创建系统配置表（可选）
DROP TABLE IF EXISTS system_config;

CREATE TABLE system_config (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value TEXT DEFAULT NULL COMMENT '配置值',
    config_type VARCHAR(50) DEFAULT NULL COMMENT '配置类型',
    description VARCHAR(200) DEFAULT NULL COMMENT '配置描述',
    creator VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 插入系统配置初始数据
INSERT INTO system_config (config_key, config_value, config_type, description, creator) VALUES
('filing.audit.enabled', 'true', 'BOOLEAN', '是否启用审核流程', 'admin'),
('filing.auto.publish', 'false', 'BOOLEAN', '审核通过后是否自动发布', 'admin'),
('filing.notification.enabled', 'true', 'BOOLEAN', '是否启用通知功能', 'admin'),
('websocket.heartbeat.interval', '30000', 'NUMBER', 'WebSocket 心跳间隔 (毫秒)', 'admin'),
('redis.cache.recommend.ttl', '600', 'NUMBER', '推荐缓存过期时间 (秒)', 'admin');
