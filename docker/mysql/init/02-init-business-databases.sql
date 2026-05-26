-- ==================== My-Mall 商城 — 数据库初始化脚本 ====================
-- Docker 启动时自动执行，创建所有业务数据库

-- ==================== 中间件元数据库 ====================

-- Nacos 注册 & 配置中心
CREATE DATABASE IF NOT EXISTS `nacos_config`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- XXL-Job 调度中心
CREATE DATABASE IF NOT EXISTS `xxl_job`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Seata 分布式事务
CREATE DATABASE IF NOT EXISTS `seata`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- ==================== 业务微服务数据库（每个服务独立数据库） ====================

-- 认证服务：用户、角色、权限
CREATE DATABASE IF NOT EXISTS `mall_auth`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 用户服务：会员信息、收货地址、积分
CREATE DATABASE IF NOT EXISTS `mall_user`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 商品服务：SPU、SKU、分类、品牌、属性
CREATE DATABASE IF NOT EXISTS `mall_product`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 库存服务：库存、预占记录、出入库流水
CREATE DATABASE IF NOT EXISTS `mall_inventory`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 订单服务：订单主表、订单明细、订单状态流转
CREATE DATABASE IF NOT EXISTS `mall_order`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 秒杀服务：秒杀专场、秒杀商品、秒杀记录
CREATE DATABASE IF NOT EXISTS `mall_seckill`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 支付服务：支付流水、对账记录
CREATE DATABASE IF NOT EXISTS `mall_payment`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 优惠券服务：优惠券模板、领取记录、核销记录
CREATE DATABASE IF NOT EXISTS `mall_coupon`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- ==================== Seata AT 模式 undo_log 表（需要在每个业务库创建） ====================
-- 以下在 mall_inventory、mall_order 库中各执行一次

USE mall_inventory;
CREATE TABLE IF NOT EXISTS `undo_log` (
    `id`            BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `branch_id`     BIGINT(20)   NOT NULL COMMENT '分支事务ID',
    `xid`           VARCHAR(128) NOT NULL COMMENT '全局事务ID',
    `context`       VARCHAR(256) NOT NULL COMMENT 'undo_log上下文',
    `rollback_info` LONGBLOB     NOT NULL COMMENT '回滚信息',
    `log_status`    INT(11)      NOT NULL COMMENT '日志状态',
    `log_created`   DATETIME(6)  NOT NULL COMMENT '日志创建时间',
    `log_modified`  DATETIME(6)  NOT NULL COMMENT '日志修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AT事务undo日志';

USE mall_order;
CREATE TABLE IF NOT EXISTS `undo_log` (
    `id`            BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `branch_id`     BIGINT(20)   NOT NULL COMMENT '分支事务ID',
    `xid`           VARCHAR(128) NOT NULL COMMENT '全局事务ID',
    `context`       VARCHAR(256) NOT NULL COMMENT 'undo_log上下文',
    `rollback_info` LONGBLOB     NOT NULL COMMENT '回滚信息',
    `log_status`    INT(11)      NOT NULL COMMENT '日志状态',
    `log_created`   DATETIME(6)  NOT NULL COMMENT '日志创建时间',
    `log_modified`  DATETIME(6)  NOT NULL COMMENT '日志修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AT事务undo日志';
