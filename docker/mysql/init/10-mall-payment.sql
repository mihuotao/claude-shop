-- ==================== mall-payment：支付服务数据库 ====================

USE mall_payment;

-- ==================== 支付流水表 ====================
DROP TABLE IF EXISTS `pay_record`;
CREATE TABLE `pay_record` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '支付ID',
    `pay_no`          VARCHAR(32)   NOT NULL COMMENT '支付流水号',
    `order_no`        VARCHAR(32)   NOT NULL COMMENT '订单编号',
    `order_id`        BIGINT        NOT NULL COMMENT '订单ID',
    `member_id`       BIGINT        NOT NULL COMMENT '会员ID',
    `pay_amount`      DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `pay_type`        TINYINT       NOT NULL COMMENT '1支付宝 2微信 3银行卡',
    `pay_status`      TINYINT       NOT NULL DEFAULT 0 COMMENT '0待支付 1支付成功 2支付失败 3已退款',
    `trade_no`        VARCHAR(64)   DEFAULT NULL COMMENT '第三方交易号',
    `callback_data`   JSON          DEFAULT NULL COMMENT '回调原始数据',
    `callback_time`   DATETIME      DEFAULT NULL COMMENT '回调时间',
    `refund_amount`   DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
    `refund_time`     DATETIME      DEFAULT NULL COMMENT '退款时间',
    `refund_reason`   VARCHAR(500)  DEFAULT NULL COMMENT '退款原因',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pay_no` (`pay_no`),
    UNIQUE KEY `uk_order_no` (`order_no`) COMMENT '一订单一支付',
    KEY `idx_member_id` (`member_id`),
    KEY `idx_pay_status` (`pay_status`),
    KEY `idx_trade_no` (`trade_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付流水表';

-- ==================== 退款记录表 ====================
DROP TABLE IF EXISTS `pay_refund`;
CREATE TABLE `pay_refund` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT,
    `refund_no`       VARCHAR(32)   NOT NULL COMMENT '退款流水号',
    `pay_no`          VARCHAR(32)   NOT NULL COMMENT '原支付流水号',
    `order_no`        VARCHAR(32)   NOT NULL COMMENT '原订单编号',
    `member_id`       BIGINT        NOT NULL COMMENT '会员ID',
    `refund_amount`   DECIMAL(10,2) NOT NULL COMMENT '退款金额',
    `refund_reason`   VARCHAR(500)  DEFAULT NULL COMMENT '退款原因',
    `refund_status`   TINYINT       DEFAULT 0 COMMENT '0退款中 1退款成功 2退款失败',
    `trade_no`        VARCHAR(64)   DEFAULT NULL COMMENT '第三方退款交易号',
    `callback_data`   JSON          DEFAULT NULL COMMENT '回调数据',
    `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_refund_no` (`refund_no`),
    KEY `idx_pay_no` (`pay_no`),
    KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款记录表';

-- ==================== 幂等表（防重复支付） ====================
DROP TABLE IF EXISTS `pay_idempotent`;
CREATE TABLE `pay_idempotent` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `idempotent_key` VARCHAR(128) NOT NULL COMMENT '幂等键',
    `biz_type`     VARCHAR(32)  NOT NULL COMMENT '业务类型：PAY/REFUND',
    `status`       TINYINT      DEFAULT 0 COMMENT '0处理中 1已完成',
    `result_data`  JSON         DEFAULT NULL COMMENT '处理结果',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_idempotent_key` (`idempotent_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付幂等表';

-- ==================== 测试数据 ====================
-- 支付记录（与订单表对应）
INSERT INTO `pay_record` (`id`, `pay_no`, `order_no`, `order_id`, `member_id`, `pay_amount`, `pay_type`, `pay_status`, `trade_no`, `callback_time`, `create_time`) VALUES
(1,  'PAY202405010001', 'ORD202405010001', 1,  2,  6999.00, 2, 1, 'WX20240501103000', '2024-05-01 10:30:00', '2024-05-01 10:00:00'),
(2,  'PAY202405020002', 'ORD202405020002', 2,  3,  9799.00, 1, 1, 'ALI20240502142000','2024-05-02 14:20:00', '2024-05-02 14:00:00'),
(3,  'PAY202405030003', 'ORD202405030003', 3,  4,  4999.00, 2, 1, 'WX20240503091500', '2024-05-03 09:15:00', '2024-05-03 09:00:00'),
(4,  'PAY202405040004', 'ORD202405040004', 4,  2,  7999.00, 2, 1, 'WX20240504110000', '2024-05-04 11:00:00', '2024-05-04 10:30:00'),
(5,  'PAY202405050005', 'ORD202405050005', 5,  6,  1409.00, 1, 1, 'ALI20240505160000','2024-05-05 16:00:00', '2024-05-05 15:30:00'),
(6,  'PAY202405060006', 'ORD202405060006', 6,  7,  3499.00, 2, 1, 'WX20240506084500', '2024-05-06 08:45:00', '2024-05-06 08:30:00'),
(7,  'PAY202405070007', 'ORD202405070007', 7,  8,  799.00,  2, 1, 'WX20240507120000', '2024-05-07 12:00:00', '2024-05-07 11:30:00'),
(8,  'PAY202405080008', 'ORD202405080008', 8,  9,  11499.00,1, 1, 'ALI20240508100000','2024-05-08 10:00:00', '2024-05-08 09:30:00'),
(9,  'PAY202405090009', 'ORD202405090009', 9,  10, 4799.00, 2, 1, 'WX20240509153000', '2024-05-09 15:30:00', '2024-05-09 15:00:00'),
(10, 'PAY202405100010', 'ORD202405100010', 10, 4,  799.00,  2, 1, 'WX20240510110000', '2024-05-10 11:00:00', '2024-05-10 10:30:00'),
(11, 'PAY202405110011', 'ORD202405110011', 11, 2,  5399.00, 2, 1, 'WX20240511140000', '2024-05-11 14:00:00', '2024-05-11 13:30:00'),
(12, 'PAY202405120012', 'ORD202405120012', 12, 13, 1080.00, 1, 1, 'ALI20240512090000','2024-05-12 09:00:00', '2024-05-12 08:30:00'),
(13, 'PAY202405130013', 'ORD202405130013', 13, 15, 4699.00, 2, 1, 'WX20240513160000', '2024-05-13 16:00:00', '2024-05-13 15:30:00'),
(14, 'PAY202405140014', 'ORD202405140014', 14, 3,  3499.00, 2, 1, 'WX20240514103000', '2024-05-14 10:30:00', '2024-05-14 10:00:00'),
(15, 'PAY202405150015', 'ORD202405150015', 15, 18, 1588.00, 2, 1, 'WX20240515120000', '2024-05-15 12:00:00', '2024-05-15 11:30:00'),
(16, 'PAY202405190019', 'ORD202405190019', 19, 16, 760.00,  1, 1, 'ALI20240519110000','2024-05-19 11:00:00', '2024-05-19 10:30:00'),
(17, 'PAY202405200020', 'ORD202405200020', 20, 20, 980.00,  2, 1, 'WX20240520150000', '2024-05-20 15:00:00', '2024-05-20 14:30:00'),
-- 退款中的支付
(18, 'PAY202405220022', 'ORD202405220022', 22, 12, 799.00,  2, 3, 'WX20240522100000', '2024-05-22 10:00:00', '2024-05-22 09:30:00');

-- 退款记录
INSERT INTO `pay_refund` (`id`, `refund_no`, `pay_no`, `order_no`, `member_id`, `refund_amount`, `refund_status`, `create_time`) VALUES
(1, 'REF20240522001', 'PAY202405220022', 'ORD202405220022', 12, 799.00, 0, '2024-05-22 11:00:00');
