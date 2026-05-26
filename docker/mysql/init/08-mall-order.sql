-- ==================== mall-order：订单服务数据库 ====================
-- 订单主表、订单项表、订单日志表、Seata undo_log

USE mall_order;

-- ==================== 订单主表 ====================
DROP TABLE IF EXISTS `oms_order`;
CREATE TABLE `oms_order` (
    `id`                  BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`            VARCHAR(32)   NOT NULL COMMENT '订单编号',
    `member_id`           BIGINT        NOT NULL COMMENT '会员ID',
    `total_amount`        DECIMAL(10,2) NOT NULL COMMENT '商品总金额',
    `shipping_fee`        DECIMAL(10,2) DEFAULT 0.00 COMMENT '运费',
    `coupon_discount`     DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠券抵扣',
    `promotion_discount`  DECIMAL(10,2) DEFAULT 0.00 COMMENT '促销折扣',
    `payable_amount`      DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `pay_type`            TINYINT       DEFAULT 0 COMMENT '支付方式：0未支付 1支付宝 2微信 3银行卡',
    `source_type`         TINYINT       DEFAULT 1 COMMENT '来源：1PC 2APP 3小程序',
    `order_status`        TINYINT       DEFAULT 1 COMMENT '1待支付 2已支付 3已发货 4已完成 5已取消 6退款中 7已退款',
    `receiver_name`       VARCHAR(64)   NOT NULL COMMENT '收货人（快照）',
    `receiver_phone`      CHAR(11)      NOT NULL COMMENT '收货电话（快照）',
    `receiver_province`   VARCHAR(50)   NOT NULL COMMENT '省份（快照）',
    `receiver_city`       VARCHAR(50)   NOT NULL COMMENT '城市（快照）',
    `receiver_district`   VARCHAR(50)   NOT NULL COMMENT '区/县（快照）',
    `receiver_detail`     VARCHAR(255)  NOT NULL COMMENT '详细地址（快照）',
    `remark`              VARCHAR(500)  DEFAULT NULL COMMENT '订单备注',
    `payment_time`        DATETIME      DEFAULT NULL COMMENT '支付时间',
    `delivery_time`       DATETIME      DEFAULT NULL COMMENT '发货时间',
    `receive_time`        DATETIME      DEFAULT NULL COMMENT '收货时间',
    `cancel_time`         DATETIME      DEFAULT NULL COMMENT '取消时间',
    `cancel_reason`       VARCHAR(255)  DEFAULT NULL COMMENT '取消原因',
    `create_time`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_order_status` (`order_status`),
    KEY `idx_member_status` (`member_id`, `order_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- ==================== 订单项表（商品快照） ====================
DROP TABLE IF EXISTS `oms_order_item`;
CREATE TABLE `oms_order_item` (
    `id`                BIGINT        NOT NULL AUTO_INCREMENT,
    `order_id`          BIGINT        NOT NULL COMMENT '订单ID',
    `order_no`          VARCHAR(32)   NOT NULL COMMENT '订单编号',
    `sku_id`            BIGINT        NOT NULL COMMENT 'SKU ID',
    `sku_code`          VARCHAR(64)   NOT NULL COMMENT 'SKU编码',
    `sku_name`          VARCHAR(300)  NOT NULL COMMENT 'SKU名称（快照）',
    `sku_specs`         JSON          COMMENT '规格快照',
    `product_image`     VARCHAR(500)  DEFAULT NULL COMMENT '商品图片快照',
    `unit_price`        DECIMAL(10,2) NOT NULL COMMENT '下单时单价',
    `quantity`          INT           NOT NULL COMMENT '购买数量',
    `total_price`       DECIMAL(10,2) NOT NULL COMMENT '小计',
    `coupon_discount`   DECIMAL(10,2) DEFAULT 0.00 COMMENT '券分摊金额',
    `create_time`       DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_sku_id` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- ==================== 订单操作日志表 ====================
DROP TABLE IF EXISTS `oms_order_log`;
CREATE TABLE `oms_order_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `order_id`    BIGINT       NOT NULL COMMENT '订单ID',
    `order_no`    VARCHAR(32)  NOT NULL COMMENT '订单编号',
    `operator`    VARCHAR(64)  DEFAULT NULL COMMENT '操作人',
    `from_status` TINYINT      DEFAULT NULL COMMENT '变更前状态',
    `to_status`   TINYINT      DEFAULT NULL COMMENT '变更后状态',
    `remark`      VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单操作日志表';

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
-- 25条订单（覆盖各种状态）

INSERT INTO `oms_order` (`id`, `order_no`, `member_id`, `total_amount`, `shipping_fee`, `coupon_discount`, `payable_amount`, `pay_type`, `order_status`,
    `receiver_name`, `receiver_phone`, `receiver_province`, `receiver_city`, `receiver_district`, `receiver_detail`, `payment_time`, `delivery_time`, `create_time`) VALUES

(1,  'ORD202405010001', 2,  6999.00, 0,   0,    6999.00, 2, 4, '张三', '13800000002', '广东省','深圳市','南山区','科技园路88号创新大厦1202',          '2024-05-01 10:30:00','2024-05-02 09:00:00','2024-05-01 10:00:00'),
(2,  'ORD202405020002', 3,  9999.00, 0,   200,  9799.00, 1, 4, '李四', '13800000003', '上海市','上海市','浦东新区','张江高科技园区碧波路690号',    '2024-05-02 14:20:00','2024-05-03 10:00:00','2024-05-02 14:00:00'),
(3,  'ORD202405030003', 4,  4999.00, 0,   0,    4999.00, 2, 4, '王五', '13800000004', '浙江省','杭州市','余杭区','文一西路969号阿里巴巴西溪园区',  '2024-05-03 09:15:00','2024-05-04 08:00:00','2024-05-03 09:00:00'),
(4,  'ORD202405040004', 2,  7999.00, 0,   0,    7999.00, 2, 4, '张三', '13800000002', '广东省','深圳市','南山区','科技园路88号创新大厦1202',          '2024-05-04 11:00:00','2024-05-05 14:00:00','2024-05-04 10:30:00'),
(5,  'ORD202405050005', 6,  1399.00, 10,  0,    1409.00, 1, 3, '孙七', '13800000006', '四川省','成都市','高新区','天府大道中段688号国际人才城',    '2024-05-05 16:00:00','2024-05-06 10:00:00','2024-05-05 15:30:00'),
(6,  'ORD202405060006', 7,  3499.00, 0,   0,    3499.00, 2, 4, '周八', '13800000007', '湖北省','武汉市','洪山区','珞喻路1037号华中科技大学',        '2024-05-06 08:45:00','2024-05-07 09:00:00','2024-05-06 08:30:00'),
(7,  'ORD202405070007', 8,  799.00,  0,   0,    799.00,  2, 4, '吴九', '13800000008', '广东省','广州市','天河区','体育西路111号高德置地广场',        '2024-05-07 12:00:00','2024-05-08 11:00:00','2024-05-07 11:30:00'),
(8,  'ORD202405080008', 9,  11999.00,0,   500,  11499.00,1, 4, '郑十', '13800000009', '北京市','北京市','海淀区','中关村大街1号中关村梦想实验室',    '2024-05-08 10:00:00','2024-05-09 10:00:00','2024-05-08 09:30:00'),
(9,  'ORD202405090009', 10, 4799.00, 0,   0,    4799.00, 2, 4, '刘一', '13800000010', '上海市','上海市','静安区','南京西路1266号恒隆广场',           '2024-05-09 15:30:00','2024-05-10 09:00:00','2024-05-09 15:00:00'),
(10, 'ORD202405100010', 4,  799.00,  0,   0,    799.00,  2, 4, '王五', '13800000004', '浙江省','杭州市','余杭区','文一西路969号阿里巴巴西溪园区',  '2024-05-10 11:00:00','2024-05-11 08:00:00','2024-05-10 10:30:00'),
(11, 'ORD202405110011', 2,  5499.00, 0,   100,  5399.00, 2, 2, '张三', '13800000002', '广东省','深圳市','南山区','科技园路88号创新大厦1202',          '2024-05-11 14:00:00', NULL,                  '2024-05-11 13:30:00'),
(12, 'ORD202405120012', 13, 1080.00, 0,   0,    1080.00, 1, 3, '黄四', '13800000013', '浙江省','杭州市','西湖区','文三路478号华星时代广场',          '2024-05-12 09:00:00','2024-05-13 10:00:00','2024-05-12 08:30:00'),
(13, 'ORD202405130013', 15, 4799.00, 0,   100,  4699.00, 2, 4, '何六', '13800000015', '湖南省','长沙市','岳麓区','麓山南路932号岳麓书院旁',          '2024-05-13 16:00:00','2024-05-14 09:00:00','2024-05-13 15:30:00'),
(14, 'ORD202405140014', 3,  3499.00, 0,   0,    3499.00, 2, 4, '李四', '13800000003', '上海市','上海市','闵行区','七莘路3333号万科城市花园12号',     '2024-05-14 10:30:00','2024-05-15 14:00:00','2024-05-14 10:00:00'),
(15, 'ORD202405150015', 18, 1588.00, 0,   0,    1588.00, 2, 4, '宋九', '13800000018', '北京市','北京市','朝阳区','望京SOHO T1 15层',               '2024-05-15 12:00:00','2024-05-16 09:00:00','2024-05-15 11:30:00'),
-- 待支付订单
(16, 'ORD202405160016', 5,  139.00,  0,   0,    139.00,  0, 1, '赵六', '13800000005', '江苏省','南京市','鼓楼区','汉中路1号金陵饭店',               NULL, NULL,'2024-05-16 10:00:00'),
(17, 'ORD202405170017', 11, 760.00,  0,   0,    760.00,  0, 1, '陈二', '13800000011', '广东省','深圳市','宝安区','新安街道翻身路138号',             NULL, NULL,'2024-05-17 14:00:00'),
(18, 'ORD202405180018', 14, 799.00,  0,   0,    799.00,  0, 1, '林五', '13800000014', '福建省','厦门市','思明区','环岛路188号曾厝垵文创村',         NULL, NULL,'2024-05-18 09:00:00'),
-- 待发货
(19, 'ORD202405190019', 16, 760.00,  0,   0,    760.00,  1, 2, '罗七', '13800000016', '北京市','北京市','东城区','王府井大街138号',                  '2024-05-19 11:00:00',NULL,'2024-05-19 10:30:00'),
(20, 'ORD202405200020', 20, 1080.00, 0,   100,  980.00,  2, 2, '韩五', '13800000020', '陕西省','西安市','雁塔区','长安南路300号',                   '2024-05-20 15:00:00',NULL,'2024-05-20 14:30:00'),
-- 已取消
(21, 'ORD202405210021', 17, 6499.00, 0,   0,    6499.00, 0, 5, '梁八', '13800000017', '重庆市','重庆市','渝中区','解放碑民族路188号WFC',            NULL, NULL,'2024-05-21 08:00:00'),
-- 退款中
(22, 'ORD202405220022', 12, 799.00,  0,   0,    799.00,  2, 6, '杨三', '13800000012', '重庆市','重庆市','江北区','观音桥步行街8号',                  '2024-05-22 10:00:00',NULL,'2024-05-22 09:30:00'),
-- 待收货
(23, 'ORD202405230023', 5,  3499.00, 0,   0,    3499.00, 1, 3, '赵六', '13800000005', '江苏省','南京市','鼓楼区','汉中路1号金陵饭店',               '2024-05-23 08:00:00','2024-05-24 10:00:00','2024-05-23 07:30:00'),
(24, 'ORD202405240024', 19, 760.00,  0,   0,    760.00,  2, 3, '唐三', '13800000019', '广东省','广州市','越秀区','北京路步行街168号',                '2024-05-24 09:00:00','2024-05-25 09:00:00','2024-05-24 08:30:00'),
(25, 'ORD202405250025', 6,  6999.00, 0,   0,    6999.00, 2, 1, '孙七', '13800000006', '四川省','成都市','高新区','天府大道中段688号国际人才城',    NULL, NULL,'2024-05-25 10:00:00');

-- 订单项
INSERT INTO `oms_order_item` (`order_id`, `order_no`, `sku_id`, `sku_code`, `sku_name`, `unit_price`, `quantity`, `total_price`) VALUES
(1,  'ORD202405010001', 2001, 'M60P-12-256-BLK', '华为 Mate 60 Pro 12+256G 雅丹黑',   6999.00, 1, 6999.00),
(2,  'ORD202405020002', 2004, 'IP15PM-256-NAT',  'iPhone 15 Pro Max 256G 原色钛金属', 9999.00, 1, 9999.00),
(3,  'ORD202405030003', 2007, 'MI14P-12-256-BLK', '小米 14 Pro 12+256G 黑色',           4999.00, 1, 4999.00),
(4,  'ORD202405040004', 2002, 'M60P-12-512-WHT', '华为 Mate 60 Pro 12+512G 白沙银',   7999.00, 1, 7999.00),
(5,  'ORD202405050005', 2018, 'SZS-GIFT-2010',   '三只松鼠 坚果大礼包 2010g/盒',        139.00,  10,1390.00),
(6,  'ORD202405060006', 2013, 'GREE-YJ3-15-D',   '格力 云锦III 1.5匹 新一级能效',       3499.00, 1, 3499.00),
(7,  'ORD202405070007', 2015, 'NK-AF1-WHT-40',   '耐克 Air Force 1 白色 40码',         799.00,  1, 799.00),
(8,  'ORD202405080008', 2005, 'IP15PM-512-BLK',  'iPhone 15 Pro Max 512G 黑色钛金属', 11999.00, 1,11999.00),
(9,  'ORD202405090009', 2010, 'IPAIR-M2-128-SLV','iPad Air M2 11英寸 128G 星光色',     4799.00, 1, 4799.00),
(10, 'ORD202405100010', 2016, 'NK-AF1-WHT-42',   '耐克 Air Force 1 白色 42码',         799.00,  1, 799.00),
(11, 'ORD202405110011', 2008, 'MI14P-16-512-WHT', '小米 14 Pro 16+512G 白色',           5499.00, 1, 5499.00),
(12, 'ORD202405120012', 2020, 'LANC-ABS-50ML',   '兰蔻 小黑瓶精华肌底液 50ml',          1080.00, 1, 1080.00),
(13, 'ORD202405130013', 2010, 'IPAIR-M2-128-SLV','iPad Air M2 11英寸 128G 星光色',     4799.00, 1, 4799.00),
(14, 'ORD202405140014', 2013, 'GREE-YJ3-15-D',   '格力 云锦III 1.5匹 新一级能效',       3499.00, 1, 3499.00),
(15, 'ORD202405150015', 2023, 'HWGT4-46-BLK',    '华为 Watch GT 4 46mm 曜石黑',        1588.00, 1, 1588.00),
(16, 'ORD202405160016', 2018, 'SZS-GIFT-2010',   '三只松鼠 坚果大礼包 2010g/盒',        139.00,  1, 139.00),
(17, 'ORD202405170017', 2019, 'LANC-ABS-30ML',   '兰蔻 小黑瓶精华肌底液 30ml',          760.00,  1, 760.00),
(18, 'ORD202405180018', 2015, 'NK-AF1-WHT-40',   '耐克 Air Force 1 白色 40码',         799.00,  1, 799.00),
(19, 'ORD202405190019', 2019, 'LANC-ABS-30ML',   '兰蔻 小黑瓶精华肌底液 30ml',          760.00,  1, 760.00),
(20, 'ORD202405200020', 2020, 'LANC-ABS-50ML',   '兰蔻 小黑瓶精华肌底液 50ml',          1080.00, 1, 1080.00),
(21, 'ORD202405210021', 2009, 'MI14P-16-1TB-TIT','小米 14 Pro 16+1TB 钛金属特别版',     6499.00, 1, 6499.00),
(22, 'ORD202405220022', 2017, 'NK-AF1-BLK-41',   '耐克 Air Force 1 黑色 41码',         799.00,  1, 799.00),
(23, 'ORD202405230023', 2013, 'GREE-YJ3-15-D',   '格力 云锦III 1.5匹 新一级能效',       3499.00, 1, 3499.00),
(24, 'ORD202405240024', 2019, 'LANC-ABS-30ML',   '兰蔻 小黑瓶精华肌底液 30ml',          760.00,  1, 760.00),
(25, 'ORD202405250025', 2001, 'M60P-12-256-BLK', '华为 Mate 60 Pro 12+256G 雅丹黑',   6999.00, 1, 6999.00);
