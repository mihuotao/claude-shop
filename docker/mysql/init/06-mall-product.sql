-- ==================== mall-product：商品服务数据库 ====================
-- SPU/SKU、分类、品牌、规格属性

USE mall_product;

-- ==================== 商品分类表（三级分类） ====================
DROP TABLE IF EXISTS `pms_category`;
CREATE TABLE `pms_category` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `parent_id`   BIGINT       NOT NULL DEFAULT 0 COMMENT '父级ID（0=一级）',
    `name`        VARCHAR(100) NOT NULL COMMENT '分类名称',
    `level`       TINYINT      NOT NULL DEFAULT 1 COMMENT '层级：1/2/3',
    `icon`        VARCHAR(500) DEFAULT NULL COMMENT '分类图标',
    `sort_order`  INT          DEFAULT 0 COMMENT '排序',
    `status`      TINYINT      DEFAULT 1 COMMENT '0禁用 1启用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- ==================== 品牌表 ====================
DROP TABLE IF EXISTS `pms_brand`;
CREATE TABLE `pms_brand` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '品牌ID',
    `name`        VARCHAR(100) NOT NULL COMMENT '品牌名称',
    `logo`        VARCHAR(500) DEFAULT NULL COMMENT '品牌Logo',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '品牌描述',
    `first_letter` CHAR(1)     DEFAULT NULL COMMENT '首字母',
    `sort_order`  INT          DEFAULT 0 COMMENT '排序',
    `status`      TINYINT      DEFAULT 1 COMMENT '0禁用 1启用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`),
    KEY `idx_first_letter` (`first_letter`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌表';

-- ==================== SPU表（标准化产品单元） ====================
DROP TABLE IF EXISTS `pms_spu`;
CREATE TABLE `pms_spu` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'SPU ID',
    `spu_code`    VARCHAR(32)   NOT NULL COMMENT 'SPU编码',
    `spu_name`    VARCHAR(200)  NOT NULL COMMENT '产品名称',
    `category_id` BIGINT        NOT NULL COMMENT '分类ID',
    `brand_id`    BIGINT        DEFAULT NULL COMMENT '品牌ID',
    `description` TEXT          COMMENT '产品描述',
    `main_image`  VARCHAR(500)  DEFAULT NULL COMMENT '主图URL',
    `sales`       INT           DEFAULT 0 COMMENT '累计销量',
    `status`      TINYINT       DEFAULT 1 COMMENT '0下架 1上架',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT       DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_spu_code` (`spu_code`),
    KEY `idx_category` (`category_id`),
    KEY `idx_brand` (`brand_id`),
    KEY `idx_status` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SPU商品表';

-- ==================== SKU表（库存量单位） ====================
DROP TABLE IF EXISTS `pms_sku`;
CREATE TABLE `pms_sku` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
    `spu_id`      BIGINT        NOT NULL COMMENT 'SPU ID',
    `sku_code`    VARCHAR(64)   NOT NULL COMMENT 'SKU编码',
    `sku_name`    VARCHAR(300)  NOT NULL COMMENT 'SKU名称（含规格）',
    `price`       DECIMAL(10,2) NOT NULL COMMENT '售价',
    `cost_price`  DECIMAL(10,2) DEFAULT NULL COMMENT '成本价',
    `market_price` DECIMAL(10,2) DEFAULT NULL COMMENT '市场价',
    `specs`       JSON          COMMENT '规格JSON: {"颜色":"深空黑","存储":"256G"}',
    `weight`      DECIMAL(8,2)  DEFAULT NULL COMMENT '重量（克）',
    `main_image`  VARCHAR(500)  DEFAULT NULL COMMENT 'SKU主图',
    `status`      TINYINT       DEFAULT 1 COMMENT '0禁用 1启用 2预售',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sku_code` (`sku_code`),
    KEY `idx_spu_id` (`spu_id`),
    KEY `idx_price` (`price`),
    KEY `idx_status_price` (`status`, `price`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SKU商品表';

-- ==================== 规格名表 ====================
DROP TABLE IF EXISTS `pms_spec`;
CREATE TABLE `pms_spec` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '规格ID',
    `spu_id`     BIGINT      DEFAULT NULL COMMENT 'SPU ID（NULL=全局规格）',
    `spec_name`  VARCHAR(64) NOT NULL COMMENT '规格名称（颜色/尺寸/内存）',
    `sort_order` INT         DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_spu_id` (`spu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规格名称表';

-- ==================== 规格值表 ====================
DROP TABLE IF EXISTS `pms_spec_value`;
CREATE TABLE `pms_spec_value` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '规格值ID',
    `spec_id`    BIGINT       NOT NULL COMMENT '规格ID',
    `value_name` VARCHAR(128) NOT NULL COMMENT '规格值（红色/XL/256G）',
    `sort_order` INT          DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_spec_id` (`spec_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规格值表';

-- ==================== SKU-规格值关联表 ====================
DROP TABLE IF EXISTS `pms_sku_spec_value`;
CREATE TABLE `pms_sku_spec_value` (
    `id`              BIGINT NOT NULL AUTO_INCREMENT,
    `sku_id`          BIGINT NOT NULL COMMENT 'SKU ID',
    `spec_value_id`   BIGINT NOT NULL COMMENT '规格值ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sku_spec` (`sku_id`, `spec_value_id`),
    KEY `idx_spec_value` (`spec_value_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SKU规格值关联表';

-- ==================== 商品图片表 ====================
DROP TABLE IF EXISTS `pms_spu_image`;
CREATE TABLE `pms_spu_image` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `spu_id`     BIGINT       NOT NULL COMMENT 'SPU ID',
    `image_url`  VARCHAR(500) NOT NULL COMMENT '图片URL',
    `sort_order` INT          DEFAULT 0 COMMENT '排序',
    `is_main`    TINYINT      DEFAULT 0 COMMENT '0否 1主图',
    PRIMARY KEY (`id`),
    KEY `idx_spu_id` (`spu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片表';

-- ==================== 测试数据 ====================

-- 分类数据（三级：家电→手机→智能手机）
INSERT INTO `pms_category` (`id`, `parent_id`, `name`, `level`, `sort_order`) VALUES
-- 一级
(1,  0, '手机数码',    1, 10),
(2,  0, '电脑办公',    1, 20),
(3,  0, '家用电器',    1, 30),
(4,  0, '服饰鞋包',    1, 40),
(5,  0, '食品生鲜',    1, 50),
(6,  0, '美妆个护',    1, 60),
(7,  0, '运动户外',    1, 70),
(8,  0, '图书文娱',    1, 80),
-- 二级（手机数码）
(11, 1, '智能手机',    2, 1),
(12, 1, '平板电脑',    2, 2),
(13, 1, '智能手表',    2, 3),
(14, 1, '耳机音箱',    2, 4),
-- 二级（电脑办公）
(21, 2, '笔记本',      2, 1),
(22, 2, '台式机',      2, 2),
(23, 2, '显示器',      2, 3),
(24, 2, '键鼠配件',    2, 4),
-- 二级（家用电器）
(31, 3, '空调',        2, 1),
(32, 3, '冰箱',        2, 2),
(33, 3, '洗衣机',      2, 3),
(34, 3, '厨房电器',    2, 4),
-- 二级（服饰鞋包）
(41, 4, '男装',        2, 1),
(42, 4, '女装',        2, 2),
(43, 4, '运动鞋',      2, 3),
(44, 4, '箱包',        2, 4),
-- 二级（食品生鲜）
(51, 5, '休闲零食',    2, 1),
(52, 5, '饮料冲调',    2, 2),
(53, 5, '生鲜水果',    2, 3),
-- 二级（美妆个护）
(61, 6, '面部护肤',    2, 1),
(62, 6, '彩妆',        2, 2);

-- 品牌数据
INSERT INTO `pms_brand` (`id`, `name`, `first_letter`, `description`, `sort_order`) VALUES
(1,  '华为',   'H', '华为技术有限公司',  10),
(2,  '小米',   'X', '小米科技',           20),
(3,  'Apple',  'A', '苹果公司',           30),
(4,  '联想',   'L', '联想集团',           40),
(5,  '格力',   'G', '格力电器',           50),
(6,  '美的',   'M', '美的集团',           60),
(7,  '耐克',   'N', 'Nike Inc.',          70),
(8,  '三只松鼠','S', '三只松鼠股份有限公司', 80),
(9,  '兰蔻',   'L', 'Lancôme Paris',      90),
(10, '戴尔',   'D', 'Dell Technologies',  100);

-- SPU数据（16个产品）
INSERT INTO `pms_spu` (`id`, `spu_code`, `spu_name`, `category_id`, `brand_id`, `description`, `sales`, `status`) VALUES
(1001, 'SPU0001', '华为 Mate 60 Pro',         11, 1, '搭载麒麟9000S芯片，卫星通话，昆仑玻璃', 5800, 1),
(1002, 'SPU0002', '华为 P60 Pro',             11, 1, '超聚光XMAGE影像，双向北斗卫星消息',     3200, 1),
(1003, 'SPU0003', '小米 14 Pro',              11, 2, '第三代骁龙8，徕卡光学镜头，澎湃OS',     4100, 1),
(1004, 'SPU0004', '小米 13',                  11, 2, '骁龙8 Gen2，徕卡影像，小屏旗舰',        2600, 1),
(1005, 'SPU0005', 'iPhone 15 Pro Max',        11, 3, 'A17 Pro芯片，钛金属设计，USB-C',        9200, 1),
(1006, 'SPU0006', 'iPhone 15',                11, 3, 'A16芯片，灵动岛，4800万像素主摄',      4100, 1),
(1007, 'SPU0007', '华为 MatePad Pro 13.2',    12, 1, '13.2英寸OLED柔性屏，天生会画',          1800, 1),
(1008, 'SPU0008', 'iPad Air M2',              12, 3, 'M2芯片，10.9英寸Liquid Retina',          1200, 1),
(1009, 'SPU0009', '华为 Watch GT 4',          13, 1, '46mm智能手表，14天续航',                  600, 1),
(1010, 'SPU0010', '联想 ThinkPad X1 Carbon',  21, 4, 'Evo认证，14英寸商务本，1.12kg',          1500, 1),
(1011, 'SPU0011', '戴尔 XPS 14',              21,10, 'Ultra 7处理器，OLED触控屏',              900, 1),
(1012, 'SPU0012', '格力 云锦III 1.5匹',       31, 5, '新一级能效，56°C高温自洁',              2200, 1),
(1013, 'SPU0013', '美的 冰箱 BCD-508WTPZM',   32, 6, '508升法式多门，双变频，净味',            1500, 1),
(1014, 'SPU0014', '耐克 Air Force 1',         43, 7, '经典空军一号，Air缓震',                   3800, 1),
(1015, 'SPU0015', '三只松鼠 坚果大礼包',      51, 8, '每日坚果，10种高端坚果组合',              12000,1),
(1016, 'SPU0016', '兰蔻 小黑瓶精华肌底液',    61, 9, '第二代小黑瓶，微生态护肤',                8500, 1);

-- SKU数据
INSERT INTO `pms_sku` (`id`, `spu_id`, `sku_code`, `sku_name`, `price`, `cost_price`, `market_price`, `specs`, `weight`, `status`) VALUES
-- Mate 60 Pro
(2001, 1001, 'M60P-12-256-BLK', '华为 Mate 60 Pro 12+256G 雅丹黑',   6999.00, 5800.00, 7499.00, '{"颜色":"雅丹黑","存储":"256G","运存":"12G"}', 225, 1),
(2002, 1001, 'M60P-12-512-WHT', '华为 Mate 60 Pro 12+512G 白沙银',   7999.00, 6600.00, 8499.00, '{"颜色":"白沙银","存储":"512G","运存":"12G"}', 225, 1),
(2003, 1001, 'M60P-12-1TB-GRN', '华为 Mate 60 Pro 12+1TB 雅川青',    8999.00, 7500.00, 9499.00, '{"颜色":"雅川青","存储":"1TB",  "运存":"12G"}', 225, 1),
-- iPhone 15 Pro Max
(2004, 1005, 'IP15PM-256-NAT', 'iPhone 15 Pro Max 256G 原色钛金属',   9999.00, 8200.00,10999.00, '{"颜色":"原色钛金属","存储":"256G"}', 221, 1),
(2005, 1005, 'IP15PM-512-BLK', 'iPhone 15 Pro Max 512G 黑色钛金属',  11999.00, 9800.00,12999.00, '{"颜色":"黑色钛金属","存储":"512G"}', 221, 1),
(2006, 1005, 'IP15PM-1TB-BLU', 'iPhone 15 Pro Max 1TB 蓝色钛金属',   13999.00,11500.00,14999.00, '{"颜色":"蓝色钛金属","存储":"1TB"}',  221, 1),
-- 小米 14 Pro
(2007, 1003, 'MI14P-12-256-BLK','小米 14 Pro 12+256G 黑色',           4999.00, 4000.00, 5299.00, '{"颜色":"黑色","存储":"256G"}', 223, 1),
(2008, 1003, 'MI14P-16-512-WHT','小米 14 Pro 16+512G 白色',           5499.00, 4400.00, 5799.00, '{"颜色":"白色","存储":"512G"}', 223, 1),
(2009, 1003, 'MI14P-16-1TB-TIT','小米 14 Pro 16+1TB 钛金属特别版',    6499.00, 5200.00, 6799.00, '{"颜色":"钛金属","存储":"1TB"}',  230, 1),
-- iPad Air M2
(2010, 1008, 'IPAIR-M2-128-SLV','iPad Air M2 11英寸 128G 星光色',     4799.00, 3800.00, 4999.00, '{"颜色":"星光色","存储":"128G"}', 462, 1),
(2011, 1008, 'IPAIR-M2-256-SPG','iPad Air M2 11英寸 256G 深空灰',     5599.00, 4500.00, 5799.00, '{"颜色":"深空灰","存储":"256G"}', 462, 1),
(2012, 1008, 'IPAIR-M2-512-PUR','iPad Air M2 13英寸 512G 紫色',       7399.00, 6000.00, 7599.00, '{"颜色":"紫色",  "存储":"512G"}', 618, 1),
-- 格力空调
(2013, 1012, 'GREE-YJ3-15-D','格力 云锦III 1.5匹 新一级能效',          3499.00, 2600.00, 3999.00, NULL, 28500, 1),
-- 美的冰箱
(2014, 1013, 'MD-BCD508-D','美的 BCD-508WTPZM 508升法式多门',          5999.00, 4500.00, 6999.00, NULL, 85000, 1),
-- 耐克
(2015, 1014, 'NK-AF1-WHT-40','耐克 Air Force 1 白色 40码',             799.00,  480.00,  899.00,  '{"颜色":"白色","尺码":"40"}', 900, 1),
(2016, 1014, 'NK-AF1-WHT-42','耐克 Air Force 1 白色 42码',             799.00,  480.00,  899.00,  '{"颜色":"白色","尺码":"42"}', 920, 1),
(2017, 1014, 'NK-AF1-BLK-41','耐克 Air Force 1 黑色 41码',             799.00,  480.00,  899.00,  '{"颜色":"黑色","尺码":"41"}', 910, 1),
-- 三只松鼠
(2018, 1015, 'SZS-GIFT-2010','三只松鼠 坚果大礼包 2010g/盒',           139.00,  85.00,   169.00,  NULL, 2010, 1),
-- 兰蔻小黑瓶
(2019, 1016, 'LANC-ABS-30ML','兰蔻 小黑瓶精华肌底液 30ml',             760.00,  450.00,  860.00,  '{"规格":"30ml"}', 60, 1),
(2020, 1016, 'LANC-ABS-50ML','兰蔻 小黑瓶精华肌底液 50ml',            1080.00, 680.00,  1200.00, '{"规格":"50ml"}', 90, 1),
-- ThinkPad
(2021, 1010, 'TP-X1C-I7-16-512','ThinkPad X1 Carbon i7 16+512G',      9999.00, 7800.00, 10999.00, '{"处理器":"i7-1365U","内存":"16G","硬盘":"512G"}', 1120, 1),
(2022, 1010, 'TP-X1C-I7-32-1TB','ThinkPad X1 Carbon i7 32+1TB',      12999.00,10200.00, 13999.00, '{"处理器":"i7-1370P","内存":"32G","硬盘":"1TB"}',  1120, 1),
-- 华为 Watch GT 4
(2023, 1009, 'HWGT4-46-BLK','华为 Watch GT 4 46mm 曜石黑',            1588.00, 1100.00, 1788.00, '{"颜色":"曜石黑","尺寸":"46mm"}', 48, 1),
(2024, 1009, 'HWGT4-41-WHT','华为 Watch GT 4 41mm 珍珠白',            1488.00, 1050.00, 1688.00, '{"颜色":"珍珠白","尺寸":"41mm"}', 37, 1),
-- 戴尔 XPS
(2025, 1011, 'XPS14-ULT7-16-512','戴尔 XPS 14 Ultra 7 16+512G',       10999.00,8500.00, 11999.00, NULL, 1680, 1);
