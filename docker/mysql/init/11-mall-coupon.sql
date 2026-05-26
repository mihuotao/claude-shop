-- ==================== mall-coupon：优惠券服务数据库 ====================

USE mall_coupon;

-- ==================== 优惠券模板表 ====================
DROP TABLE IF EXISTS `cpn_template`;
CREATE TABLE `cpn_template` (
    `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '模板ID',
    `name`             VARCHAR(100)  NOT NULL COMMENT '券名称',
    `type`             TINYINT       NOT NULL COMMENT '1满减券 2折扣券 3立减券',
    `face_value`       DECIMAL(10,2) NOT NULL COMMENT '面值（满减金额/立减金额/折扣率）',
    `threshold`        DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '使用门槛（0=无门槛）',
    `max_discount`     DECIMAL(10,2) DEFAULT NULL COMMENT '最大折扣金额（折扣券适用）',
    `total_quantity`   INT           NOT NULL COMMENT '总发行量',
    `issued_quantity`  INT           NOT NULL DEFAULT 0 COMMENT '已发放量',
    `per_user_limit`   INT           DEFAULT 1 COMMENT '每人限领',
    `valid_days`       INT           NOT NULL COMMENT '领取后有效期天数',
    `start_time`       DATETIME      DEFAULT NULL COMMENT '领取开始时间',
    `end_time`         DATETIME      DEFAULT NULL COMMENT '领取结束时间',
    `status`           TINYINT       DEFAULT 1 COMMENT '0停用 1启用',
    `create_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';

-- ==================== 用户优惠券表 ====================
DROP TABLE IF EXISTS `cpn_user_coupon`;
CREATE TABLE `cpn_user_coupon` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT,
    `template_id`    BIGINT        NOT NULL COMMENT '模板ID',
    `user_id`        BIGINT        NOT NULL COMMENT '用户ID',
    `coupon_code`    VARCHAR(32)   NOT NULL COMMENT '券码',
    `discount_value` DECIMAL(10,2) NOT NULL COMMENT '抵扣金额（快照）',
    `min_spend`      DECIMAL(10,2) DEFAULT 0.00 COMMENT '使用门槛（快照）',
    `status`         TINYINT       NOT NULL DEFAULT 0 COMMENT '0未使用 1锁定(下单) 2已使用 3已过期 4已退回',
    `order_id`       BIGINT        DEFAULT NULL COMMENT '核销订单ID',
    `used_time`      DATETIME      DEFAULT NULL COMMENT '使用时间',
    `expire_time`    DATETIME      NOT NULL COMMENT '过期时间',
    `receive_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_coupon_code` (`coupon_code`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_template` (`template_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_expire` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ==================== 订单优惠券关联表 ====================
DROP TABLE IF EXISTS `cpn_order_coupon`;
CREATE TABLE `cpn_order_coupon` (
    `id`               BIGINT        NOT NULL AUTO_INCREMENT,
    `order_id`         BIGINT        NOT NULL COMMENT '订单ID',
    `order_no`         VARCHAR(32)   NOT NULL COMMENT '订单编号',
    `user_coupon_id`   BIGINT        NOT NULL COMMENT '用户券ID',
    `template_id`      BIGINT        NOT NULL COMMENT '模板ID',
    `applied_amount`   DECIMAL(10,2) NOT NULL COMMENT '实际抵扣金额',
    `status`           TINYINT       DEFAULT 1 COMMENT '1已使用 2已退回',
    `create_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_coupon` (`user_coupon_id`) COMMENT '一券一单',
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单优惠券关联表';

-- ==================== 测试数据 ====================

-- 优惠券模板
INSERT INTO `cpn_template` (`id`, `name`, `type`, `face_value`, `threshold`, `total_quantity`, `issued_quantity`, `valid_days`, `start_time`, `end_time`, `status`) VALUES
(1, '新人满200减20',     1, 20.00,  200.00, 10000, 1200, 30, NULL, NULL, 1),
(2, '满500减50优惠券',    1, 50.00,  500.00, 5000,  800,  30, NULL, NULL, 1),
(3, '满1000减100',       1, 100.00, 1000.00, 3000,  450,  30, NULL, NULL, 1),
(4, '满3000减300',       1, 300.00, 3000.00, 1000,  120,  30, NULL, NULL, 1),
(5, '全场9折券',          2, 0.90,   0.00,    5000,  900,  15, NULL, NULL, 1),
(6, '全场8折券（最高减200）',2, 0.80,   0.00,    2000,  300,  7,  NULL, NULL, 1),
(7, '无门槛立减10元',     3, 10.00,  0.00,    20000, 3500, 60, NULL, NULL, 1),
(8, '618专属 满1000减150', 1, 150.00, 1000.00, 5000,  0,    3,  NULL, NULL, 1);

UPDATE `cpn_template` SET `max_discount` = 200.00 WHERE `id` = 6;

-- 用户优惠券（已领取的券）
INSERT INTO `cpn_user_coupon` (`id`, `template_id`, `user_id`, `coupon_code`, `discount_value`, `min_spend`, `status`, `order_id`, `used_time`, `expire_time`, `receive_time`) VALUES
-- 张三的券
(1,  1, 2, 'CPN0000000001', 20.00,  200.00,  2, 1,  '2024-05-01 10:30:00', '2024-06-30 23:59:59', '2024-05-01 09:00:00'),
(2,  2, 2, 'CPN0000000002', 50.00,  500.00,  2, 11, '2024-05-11 14:00:00', '2024-06-30 23:59:59', '2024-05-01 09:00:00'),
(3,  5, 2, 'CPN0000000003', 0.90,   0.00,    0, NULL, NULL,                  '2024-06-30 23:59:59', '2024-05-15 10:00:00'),
(4,  7, 2, 'CPN0000000004', 10.00,  0.00,    0, NULL, NULL,                  '2024-07-31 23:59:59', '2024-06-01 08:00:00'),
-- 李四的券
(5,  1, 3, 'CPN0000000005', 20.00,  200.00,  0, NULL, NULL,                  '2024-06-30 23:59:59', '2024-05-01 10:00:00'),
(6,  3, 3, 'CPN0000000006', 100.00, 1000.00, 2, 2,   '2024-05-02 14:20:00', '2024-06-30 23:59:59', '2024-05-01 10:00:00'),
(7,  7, 3, 'CPN0000000007', 10.00,  0.00,    3, NULL, NULL,                  '2024-06-01 23:59:59', '2024-05-01 10:00:00'),
-- 王五的券
(8,  2, 4, 'CPN0000000008', 50.00,  500.00,  0, NULL, NULL,                  '2024-06-30 23:59:59', '2024-05-02 11:00:00'),
(9,  4, 4, 'CPN0000000009', 300.00, 3000.00, 0, NULL, NULL,                  '2024-06-30 23:59:59', '2024-05-02 11:00:00'),
(10, 7, 4, 'CPN0000000010', 10.00,  0.00,    0, NULL, NULL,                  '2024-07-31 23:59:59', '2024-06-01 09:00:00'),
-- 其他用户的券
(11, 1, 5, 'CPN0000000011', 20.00,  200.00,  0, NULL, NULL,                  '2024-06-30 23:59:59', '2024-05-03 08:00:00'),
(12, 7, 6, 'CPN0000000012', 10.00,  0.00,    0, NULL, NULL,                  '2024-07-31 23:59:59', '2024-06-02 10:00:00'),
(13, 3, 7, 'CPN0000000013', 100.00, 1000.00, 0, NULL, NULL,                  '2024-06-30 23:59:59', '2024-05-04 09:00:00'),
(14, 5, 8, 'CPN0000000014', 0.90,   0.00,    0, NULL, NULL,                  '2024-06-30 23:59:59', '2024-05-05 10:00:00'),
(15, 6, 9, 'CPN0000000015', 0.80,   0.00,    0, NULL, NULL,                  '2024-05-12 23:59:59', '2024-05-05 10:00:00'),
(16, 2, 10,'CPN0000000016', 50.00,  500.00,  0, NULL, NULL,                  '2024-06-30 23:59:59', '2024-05-06 11:00:00'),
(17, 1, 13,'CPN0000000017', 20.00,  200.00,  0, NULL, NULL,                  '2024-06-30 23:59:59', '2024-05-07 08:00:00'),
(18, 4, 15,'CPN0000000018', 300.00, 3000.00, 2, 13,  '2024-05-13 16:00:00', '2024-06-30 23:59:59', '2024-05-08 10:00:00'),
(19, 7, 18,'CPN0000000019', 10.00,  0.00,    0, NULL, NULL,                  '2024-07-31 23:59:59', '2024-06-03 12:00:00'),
(20, 5, 20,'CPN0000000020', 0.90,   0.00,    2, 20,  '2024-05-20 15:00:00', '2024-06-30 23:59:59', '2024-05-10 09:00:00'),
(21, 7, 20,'CPN0000000021', 10.00,  0.00,    0, NULL, NULL,                  '2024-07-31 23:59:59', '2024-06-04 10:00:00');

-- 订单优惠券关联
INSERT INTO `cpn_order_coupon` (`order_id`, `order_no`, `user_coupon_id`, `template_id`, `applied_amount`) VALUES
(2,  'ORD202405020002', 6,  3, 100.00),
(11, 'ORD202405110011', 2,  2, 50.00),
(13, 'ORD202405130013', 18, 4, 100.00),
(20, 'ORD202405200020', 20, 5, 100.00);
