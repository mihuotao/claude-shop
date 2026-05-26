-- ==================== mall-seckill：秒杀服务数据库 ====================
-- 秒杀活动、秒杀商品、秒杀订单

USE mall_seckill;

-- ==================== 秒杀活动表 ====================
DROP TABLE IF EXISTS `sk_activity`;
CREATE TABLE `sk_activity` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '活动ID',
    `name`        VARCHAR(200) NOT NULL COMMENT '活动名称',
    `start_time`  DATETIME     NOT NULL COMMENT '开始时间',
    `end_time`    DATETIME     NOT NULL COMMENT '结束时间',
    `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0未开始 1进行中 2已结束',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '活动描述',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_time_status` (`start_time`, `end_time`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';

-- ==================== 秒杀商品表 ====================
DROP TABLE IF EXISTS `sk_item`;
CREATE TABLE `sk_item` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT,
    `activity_id`     BIGINT        NOT NULL COMMENT '活动ID',
    `sku_id`          BIGINT        NOT NULL COMMENT 'SKU ID',
    `sku_code`        VARCHAR(64)   NOT NULL COMMENT 'SKU编码',
    `sku_name`        VARCHAR(300)  NOT NULL COMMENT '商品名称',
    `seckill_price`   DECIMAL(10,2) NOT NULL COMMENT '秒杀价',
    `seckill_stock`   INT           NOT NULL COMMENT '秒杀总库存',
    `limit_per_user`  INT           NOT NULL DEFAULT 1 COMMENT '每人限购',
    `sort_order`      INT           DEFAULT 0 COMMENT '排序',
    `status`          TINYINT       DEFAULT 1 COMMENT '状态',
    `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_activity_sku` (`activity_id`, `sku_id`),
    KEY `idx_activity_id` (`activity_id`),
    KEY `idx_sku_id` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀商品表';

-- ==================== 秒杀订单表 ====================
DROP TABLE IF EXISTS `sk_order`;
CREATE TABLE `sk_order` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`        VARCHAR(32)   NOT NULL COMMENT '订单编号',
    `member_id`       BIGINT        NOT NULL COMMENT '会员ID',
    `activity_id`     BIGINT        NOT NULL COMMENT '活动ID',
    `sku_id`          BIGINT        NOT NULL COMMENT 'SKU ID',
    `sku_code`        VARCHAR(64)   NOT NULL COMMENT 'SKU编码',
    `seckill_price`   DECIMAL(10,2) NOT NULL COMMENT '秒杀价格',
    `quantity`        INT           NOT NULL DEFAULT 1 COMMENT '数量',
    `total_amount`    DECIMAL(10,2) NOT NULL COMMENT '总金额',
    `order_status`    TINYINT       DEFAULT 0 COMMENT '0待支付 1已支付 2已取消 3超时关闭',
    `pay_time`        DATETIME      DEFAULT NULL COMMENT '支付时间',
    `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    UNIQUE KEY `uk_member_activity_sku` (`member_id`, `activity_id`, `sku_id`) COMMENT '一人一单防重',
    KEY `idx_activity_id` (`activity_id`),
    KEY `idx_sku_id` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀订单表';

-- ==================== 测试数据 ====================

-- 秒杀活动（正在进行的 + 即将开始的）
INSERT INTO `sk_activity` (`id`, `name`, `start_time`, `end_time`, `status`, `description`) VALUES
(1, '618年中大促秒杀专场',    '2025-06-18 00:00:00', '2025-06-18 23:59:59', 0, '618年中大促主会场秒杀'),
(2, '双11巅峰秒杀',          '2025-11-11 00:00:00', '2025-11-11 23:59:59', 0, '双11巅峰24小时秒杀'),
(3, '超级品牌日-华为专场',   '2025-06-06 10:00:00', '2025-06-06 22:00:00', 0, '华为全系产品限时秒杀'),
(4, '每日秒杀-早10点场',     '2025-06-01 10:00:00', '2025-12-31 10:30:00', 0, '每日秒杀上午场');
-- 注意：status 由定时任务根据时间自动更新

-- 秒杀商品
INSERT INTO `sk_item` (`activity_id`, `sku_id`, `sku_code`, `sku_name`, `seckill_price`, `seckill_stock`, `limit_per_user`) VALUES
-- 618专场
(1, 2001, 'M60P-12-256-BLK', '华为 Mate 60 Pro 12+256G',  5999.00, 100, 1),
(1, 2004, 'IP15PM-256-NAT',  'iPhone 15 Pro Max 256G',    8999.00, 50,  1),
(1, 2007, 'MI14P-12-256-BLK', '小米 14 Pro 12+256G',      3999.00, 200, 1),
(1, 2015, 'NK-AF1-WHT-40',   '耐克 Air Force 1 白色 40码', 599.00, 300, 2),
(1, 2018, 'SZS-GIFT-2010',   '三只松鼠 坚果大礼包',         99.00,  500, 3),
-- 双11专场
(2, 2005, 'IP15PM-512-BLK',  'iPhone 15 Pro Max 512G',    9999.00, 30,  1),
(2, 2008, 'MI14P-16-512-WHT', '小米 14 Pro 16+512G',      4599.00, 150, 1),
(2, 2023, 'HWGT4-46-BLK',    '华为 Watch GT 4 46mm',      1288.00, 100, 1),
-- 华为专场
(3, 2001, 'M60P-12-256-BLK', '华为 Mate 60 Pro 12+256G',  5699.00, 50,  1),
(3, 2002, 'M60P-12-512-WHT', '华为 Mate 60 Pro 12+512G',  6999.00, 30,  1),
(3, 2003, 'M60P-12-1TB-GRN', '华为 Mate 60 Pro 12+1TB',   7999.00, 10,  1),
(3, 2023, 'HWGT4-46-BLK',    '华为 Watch GT 4 46mm',      1188.00, 50,  1),
-- 每日秒杀
(4, 2018, 'SZS-GIFT-2010',   '三只松鼠 坚果大礼包',         89.00,  100, 5),
(4, 2019, 'LANC-ABS-30ML',   '兰蔻 小黑瓶 30ml',           599.00, 50,  1),
(4, 2015, 'NK-AF1-WHT-40',   '耐克 Air Force 1 白色 40码', 499.00, 80,  2);

-- 秒杀订单（历史数据）
INSERT INTO `sk_order` (`id`, `order_no`, `member_id`, `activity_id`, `sku_id`, `sku_code`, `seckill_price`, `quantity`, `total_amount`, `order_status`, `pay_time`, `create_time`) VALUES
(1, 'SK2024060101', 2,  4, 2018, 'SZS-GIFT-2010',   89.00,  2, 178.00,  1, '2025-06-01 10:01:00', '2025-06-01 10:00:05'),
(2, 'SK2024060102', 3,  4, 2018, 'SZS-GIFT-2010',   89.00,  3, 267.00,  1, '2025-06-01 10:01:30', '2025-06-01 10:00:03'),
(3, 'SK2024060103', 5,  4, 2019, 'LANC-ABS-30ML',  599.00,  1, 599.00,  1, '2025-06-01 10:02:00', '2025-06-01 10:00:08'),
(4, 'SK2024060104', 6,  4, 2015, 'NK-AF1-WHT-40',  499.00,  1, 499.00,  2, NULL,                  '2025-06-01 10:00:12'),
(5, 'SK2024060105', 7,  4, 2018, 'SZS-GIFT-2010',   89.00,  1,  89.00,  1, '2025-06-01 10:03:00', '2025-06-01 10:00:02'),
(6, 'SK2024060106', 8,  4, 2015, 'NK-AF1-WHT-40',  499.00,  2, 998.00,  1, '2025-06-01 10:04:00', '2025-06-01 10:01:00'),
(7, 'SK2024060107', 11, 4, 2019, 'LANC-ABS-30ML',  599.00,  1, 599.00,  3, NULL,                  '2025-06-01 10:02:00'),
(8, 'SK2024060201', 2,  4, 2019, 'LANC-ABS-30ML',  599.00,  1, 599.00,  1, '2025-06-02 10:01:00', '2025-06-02 10:00:03'),
(9, 'SK2024060202', 4,  4, 2015, 'NK-AF1-WHT-40',  499.00,  1, 499.00,  1, '2025-06-02 10:02:00', '2025-06-02 10:00:07');
