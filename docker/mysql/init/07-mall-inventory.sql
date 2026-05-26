-- ==================== mall-inventory：库存服务数据库 ====================
-- 库存表、库存流水、Seata undo_log

USE mall_inventory;

-- ==================== 库存表 ====================
DROP TABLE IF EXISTS `inv_stock`;
CREATE TABLE `inv_stock` (
    `id`              BIGINT   NOT NULL AUTO_INCREMENT COMMENT '库存ID',
    `sku_id`          BIGINT   NOT NULL COMMENT 'SKU ID',
    `sku_code`        VARCHAR(64) NOT NULL COMMENT 'SKU编码',
    `warehouse_id`    BIGINT   NOT NULL DEFAULT 1 COMMENT '仓库ID',
    `total_stock`     INT      NOT NULL DEFAULT 0 COMMENT '总库存',
    `available_stock` INT      NOT NULL DEFAULT 0 COMMENT '可用库存',
    `locked_stock`    INT      NOT NULL DEFAULT 0 COMMENT '锁定库存（下单未支付）',
    `frozen_stock`    INT      NOT NULL DEFAULT 0 COMMENT '冻结库存（活动预留）',
    `min_stock`       INT      NOT NULL DEFAULT 10 COMMENT '库存预警阈值',
    `version`         INT      NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `create_time`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sku_warehouse` (`sku_id`, `warehouse_id`),
    KEY `idx_available` (`available_stock`),
    KEY `idx_warehouse` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品库存表';

-- ==================== 库存流水表 ====================
DROP TABLE IF EXISTS `inv_stock_log`;
CREATE TABLE `inv_stock_log` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `sku_id`          BIGINT       NOT NULL COMMENT 'SKU ID',
    `order_id`        BIGINT       DEFAULT NULL COMMENT '关联订单ID',
    `change_type`     TINYINT      NOT NULL COMMENT '1入库 2出库 3锁定 4释放 5冻结 6解冻 7秒杀扣减',
    `change_quantity` INT          NOT NULL COMMENT '变动数量',
    `before_stock`    INT          DEFAULT NULL COMMENT '变动前库存',
    `after_stock`     INT          DEFAULT NULL COMMENT '变动后库存',
    `remark`          VARCHAR(255) DEFAULT NULL,
    `operator`        VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_sku_time` (`sku_id`, `create_time`),
    KEY `idx_order` (`order_id`),
    KEY `idx_change_type` (`change_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动流水表';

-- ==================== Seata AT undo_log ====================
DROP TABLE IF EXISTS `undo_log`;
CREATE TABLE `undo_log` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `branch_id`     BIGINT       NOT NULL COMMENT '分支事务ID',
    `xid`           VARCHAR(128) NOT NULL COMMENT '全局事务XID',
    `context`       VARCHAR(256) NOT NULL COMMENT '序列化&压缩上下文',
    `rollback_info` LONGBLOB     NOT NULL COMMENT '前后镜像数据',
    `log_status`    INT          NOT NULL COMMENT '0正常 1全局已完成',
    `log_created`   DATETIME(6)  NOT NULL COMMENT '创建时间',
    `log_modified`  DATETIME(6)  NOT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Seata AT回滚日志';

-- ==================== 测试数据 ====================
-- SKU库存（与 mall_product.pms_sku 对应）
INSERT INTO `inv_stock` (`sku_id`, `sku_code`, `total_stock`, `available_stock`, `locked_stock`, `min_stock`) VALUES
(2001, 'M60P-12-256-BLK',   500,  500,  0, 10),
(2002, 'M60P-12-512-WHT',   300,  300,  0, 10),
(2003, 'M60P-12-1TB-GRN',   150,  150,  0, 5),
(2004, 'IP15PM-256-NAT',    800,  800,  0, 20),
(2005, 'IP15PM-512-BLK',    600,  600,  0, 15),
(2006, 'IP15PM-1TB-BLU',    200,  200,  0, 5),
(2007, 'MI14P-12-256-BLK',  1000, 1000, 0, 20),
(2008, 'MI14P-16-512-WHT',  800,  800,  0, 15),
(2009, 'MI14P-16-1TB-TIT',  300,  300,  0, 10),
(2010, 'IPAIR-M2-128-SLV',  600,  600,  0, 10),
(2011, 'IPAIR-M2-256-SPG',  450,  450,  0, 10),
(2012, 'IPAIR-M2-512-PUR',  200,  200,  0, 5),
(2013, 'GREE-YJ3-15-D',     350,  350,  0, 10),
(2014, 'MD-BCD508-D',       200,  200,  0, 5),
(2015, 'NK-AF1-WHT-40',     1200, 1200, 0, 30),
(2016, 'NK-AF1-WHT-42',     1500, 1500, 0, 30),
(2017, 'NK-AF1-BLK-41',     1000, 1000, 0, 25),
(2018, 'SZS-GIFT-2010',     5000, 5000, 0, 100),
(2019, 'LANC-ABS-30ML',     800,  800,  0, 20),
(2020, 'LANC-ABS-50ML',     600,  600,  0, 15),
(2021, 'TP-X1C-I7-16-512',  150,  150,  0, 5),
(2022, 'TP-X1C-I7-32-1TB',  100,  100,  0, 5),
(2023, 'HWGT4-46-BLK',      700,  700,  0, 15),
(2024, 'HWGT4-41-WHT',      500,  500,  0, 10),
(2025, 'XPS14-ULT7-16-512', 120,  120,  0, 5);
