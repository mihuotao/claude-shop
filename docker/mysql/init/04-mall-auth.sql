-- ==================== mall-auth：认证服务数据库 ====================
-- RBAC 权限模型：用户表、角色表、权限表、关联表

USE mall_auth;

-- ==================== 角色表 ====================
DROP TABLE IF EXISTS `auth_role`;
CREATE TABLE `auth_role` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name`   VARCHAR(64)  NOT NULL COMMENT '角色名称',
    `role_code`   VARCHAR(64)  NOT NULL COMMENT '角色编码（ROLE_ADMIN / ROLE_USER）',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ==================== 权限表 ====================
DROP TABLE IF EXISTS `auth_permission`;
CREATE TABLE `auth_permission` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `parent_id`     BIGINT       NOT NULL DEFAULT 0 COMMENT '父级权限ID（0=菜单级）',
    `perm_name`     VARCHAR(64)  NOT NULL COMMENT '权限名称',
    `perm_code`     VARCHAR(128) NOT NULL COMMENT '权限编码（如 product:create）',
    `perm_type`     TINYINT      NOT NULL DEFAULT 1 COMMENT '类型：1菜单 2按钮 3接口',
    `url`           VARCHAR(255) DEFAULT NULL COMMENT '接口路径',
    `method`        VARCHAR(10)  DEFAULT NULL COMMENT '请求方法',
    `sort_order`    INT          DEFAULT 0 COMMENT '排序',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_perm_code` (`perm_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- ==================== 用户表（认证专用） ====================
DROP TABLE IF EXISTS `auth_user`;
CREATE TABLE `auth_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(256) NOT NULL COMMENT '密码（BCrypt）',
    `nickname`    VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    `phone`       CHAR(11)     DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar`      VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `last_login`  DATETIME     DEFAULT NULL COMMENT '最后登录时间',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='认证用户表';

-- ==================== 用户-角色关联表 ====================
DROP TABLE IF EXISTS `auth_user_role`;
CREATE TABLE `auth_user_role` (
    `id`      BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ==================== 角色-权限关联表 ====================
DROP TABLE IF EXISTS `auth_role_permission`;
CREATE TABLE `auth_role_permission` (
    `id`            BIGINT NOT NULL AUTO_INCREMENT,
    `role_id`       BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`),
    KEY `idx_perm_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ==================== 刷新令牌表 ====================
DROP TABLE IF EXISTS `auth_refresh_token`;
CREATE TABLE `auth_refresh_token` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`      BIGINT       NOT NULL COMMENT '用户ID',
    `token`        VARCHAR(512) NOT NULL COMMENT '刷新令牌',
    `expire_time`  DATETIME     NOT NULL COMMENT '过期时间',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_token` (`token`(255)),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='刷新令牌表';

-- ==================== 测试数据 ====================

-- 角色
INSERT INTO `auth_role` (`id`, `role_name`, `role_code`, `description`) VALUES
(1, '超级管理员', 'ROLE_ADMIN', '拥有所有权限'),
(2, '普通用户',   'ROLE_USER',  '基础权限'),
(3, '运营人员',   'ROLE_OPERATOR', '商品/订单管理权限');

-- 权限（菜单+按钮）
INSERT INTO `auth_permission` (`id`, `parent_id`, `perm_name`, `perm_code`, `perm_type`, `url`, `method`) VALUES
-- 商品管理
(1,  0, '商品管理', 'product',          1, '/product',        NULL),
(2,  1, '商品列表', 'product:list',     2, '/product/list',   'GET'),
(3,  1, '新增商品', 'product:create',   2, '/product/create', 'POST'),
(4,  1, '编辑商品', 'product:update',   2, '/product/update', 'PUT'),
(5,  1, '删除商品', 'product:delete',   2, '/product/delete', 'DELETE'),
-- 订单管理
(6,  0, '订单管理', 'order',            1, '/order',          NULL),
(7,  6, '订单列表', 'order:list',       2, '/order/list',     'GET'),
(8,  6, '订单详情', 'order:detail',     2, '/order/detail',   'GET'),
(9,  6, '取消订单', 'order:cancel',     2, '/order/cancel',   'PUT'),
-- 秒杀管理
(10, 0, '秒杀管理', 'seckill',          1, '/seckill',        NULL),
(11, 10,'秒杀活动', 'seckill:activity', 2, '/seckill/activity','POST'),
(12, 10,'秒杀商品', 'seckill:product',  2, '/seckill/product','POST'),
-- 优惠券管理
(13, 0, '优惠券',   'coupon',           1, '/coupon',         NULL),
(14, 13,'券模板',   'coupon:template',  2, '/coupon/template','POST'),
-- 用户管理
(15, 0, '用户管理', 'user',             1, '/user',           NULL),
(16, 15,'用户列表', 'user:list',        2, '/user/list',      'GET'),
(17, 15,'用户详情', 'user:detail',      2, '/user/detail',    'GET');

-- 用户（密码：123456 BCrypt）
INSERT INTO `auth_user` (`id`, `username`, `password`, `nickname`, `phone`, `email`, `status`) VALUES
(1, 'admin',     '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '系统管理员', '13800000001', 'admin@mall.com', 1),
(2, 'zhangsan',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '张三',       '13800000002', 'zhangsan@test.com', 1),
(3, 'lisi',      '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '李四',       '13800000003', 'lisi@test.com', 1),
(4, 'wangwu',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '王五',       '13800000004', 'wangwu@test.com', 1),
(5, 'operator01','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '运营小王',   '13800000005', 'oper01@mall.com', 1);

-- 用户-角色关联
INSERT INTO `auth_user_role` (`user_id`, `role_id`) VALUES
(1, 1),  -- admin → ROLE_ADMIN
(2, 2),  -- zhangsan → ROLE_USER
(3, 2),  -- lisi → ROLE_USER
(4, 2),  -- wangwu → ROLE_USER
(5, 3);  -- operator01 → ROLE_OPERATOR

-- 角色-权限关联（管理员拥有全部权限）
INSERT INTO `auth_role_permission` (`role_id`, `permission_id`) VALUES
(1, 1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),
(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17);
-- 运营人员：商品管理 + 订单管理
INSERT INTO `auth_role_permission` (`role_id`, `permission_id`) VALUES
(3, 1),(3,2),(3,3),(3,4),
(3,6),(3,7),(3,8),(3,9);
-- 普通用户：仅浏览
INSERT INTO `auth_role_permission` (`role_id`, `permission_id`) VALUES
(2, 2),(2, 7),(2, 8);
