-- ==================== mall-user：用户服务数据库 ====================
-- 会员等级、会员信息、收货地址

USE mall_user;

-- ==================== 会员等级表 ====================
DROP TABLE IF EXISTS `ums_member_level`;
CREATE TABLE `ums_member_level` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '等级ID',
    `level_name`  VARCHAR(100)  NOT NULL COMMENT '等级名称',
    `level_code`  VARCHAR(50)   NOT NULL COMMENT '等级编码',
    `discount`    DECIMAL(10,2) NOT NULL DEFAULT 10.00 COMMENT '折扣（10.00=原价）',
    `min_point`   INT           NOT NULL DEFAULT 0 COMMENT '所需最低积分',
    `max_point`   INT           NOT NULL DEFAULT 0 COMMENT '积分上限',
    `sort`        INT           DEFAULT 0 COMMENT '排序',
    `status`      TINYINT       DEFAULT 1 COMMENT '0禁用 1启用',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_level_code` (`level_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级表';

-- ==================== 会员表 ====================
DROP TABLE IF EXISTS `ums_member`;
CREATE TABLE `ums_member` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '会员ID',
    `username`        VARCHAR(64)   NOT NULL COMMENT '用户名',
    `password`        VARCHAR(256)  NOT NULL COMMENT '密码（BCrypt）',
    `nickname`        VARCHAR(64)   DEFAULT NULL COMMENT '昵称',
    `phone`           CHAR(11)      DEFAULT NULL COMMENT '手机号',
    `email`           VARCHAR(100)  DEFAULT NULL COMMENT '邮箱',
    `avatar`          VARCHAR(500)  DEFAULT NULL COMMENT '头像URL',
    `gender`          TINYINT       DEFAULT 0 COMMENT '0未知 1男 2女',
    `birthday`        DATE          DEFAULT NULL COMMENT '生日',
    `level_id`        BIGINT        DEFAULT 1 COMMENT '会员等级ID',
    `integration`     INT           DEFAULT 0 COMMENT '积分',
    `balance`         DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
    `source_type`     TINYINT       DEFAULT 1 COMMENT '1PC 2APP 3小程序',
    `status`          TINYINT       DEFAULT 1 COMMENT '0禁用 1启用',
    `last_login_time` DATETIME      DEFAULT NULL COMMENT '最后登录',
    `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT       DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_level_id` (`level_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_nickname` (`nickname`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- ==================== 收货地址表 ====================
DROP TABLE IF EXISTS `ums_address`;
CREATE TABLE `ums_address` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    `member_id`       BIGINT       NOT NULL COMMENT '会员ID',
    `receiver_name`   VARCHAR(64)  NOT NULL COMMENT '收货人',
    `receiver_phone`  CHAR(11)     NOT NULL COMMENT '收货电话',
    `province`        VARCHAR(50)  NOT NULL COMMENT '省份',
    `city`            VARCHAR(50)  NOT NULL COMMENT '城市',
    `district`        VARCHAR(50)  NOT NULL COMMENT '区/县',
    `detail_address`  VARCHAR(255) NOT NULL COMMENT '详细地址',
    `postal_code`     VARCHAR(10)  DEFAULT NULL COMMENT '邮编',
    `is_default`      TINYINT      DEFAULT 0 COMMENT '0否 1默认',
    `tag`             VARCHAR(32)  DEFAULT NULL COMMENT '标签（家/公司/学校）',
    `status`          TINYINT      DEFAULT 1 COMMENT '0删除 1正常',
    `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_member_default` (`member_id`, `is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员收货地址表';

-- ==================== 积分流水表 ====================
DROP TABLE IF EXISTS `ums_integration_log`;
CREATE TABLE `ums_integration_log` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `member_id`    BIGINT       NOT NULL COMMENT '会员ID',
    `change_type`  TINYINT      NOT NULL COMMENT '1增加 2扣减',
    `change_value` INT          NOT NULL COMMENT '变动值',
    `before_value` INT          NOT NULL DEFAULT 0 COMMENT '变动前积分',
    `after_value`  INT          NOT NULL DEFAULT 0 COMMENT '变动后积分',
    `remark`       VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `order_id`     BIGINT       DEFAULT NULL COMMENT '关联订单',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_member_time` (`member_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分流水表';

-- ==================== 测试数据 ====================

-- 会员等级
INSERT INTO `ums_member_level` (`id`, `level_name`, `level_code`, `discount`, `min_point`, `max_point`) VALUES
(1, '普通会员', 'NORMAL',   10.00, 0,      999),
(2, '白银会员', 'SILVER',   9.50,  1000,   4999),
(3, '黄金会员', 'GOLD',     9.00,  5000,   19999),
(4, '铂金会员', 'PLATINUM', 8.50,  20000,  99999),
(5, '钻石会员', 'DIAMOND',  8.00,  100000, 999999);

-- 会员（20条真实数据）
INSERT INTO `ums_member` (`id`, `username`, `nickname`, `phone`, `email`, `gender`, `birthday`, `level_id`, `integration`, `balance`) VALUES
(1,  'admin',      '系统管理员', '13800000001', 'admin@mall.com',      1, '1990-01-15', 5, 150000, 9999.00),
(2,  'zhangsan',   '张三',       '13800000002', 'zhangsan@test.com',   1, '1992-05-20', 3, 8500,   1500.50),
(3,  'lisi',       '李四',       '13800000003', 'lisi@test.com',       2, '1995-08-12', 2, 3200,   800.00),
(4,  'wangwu',     '王五',       '13800000004', 'wangwu@test.com',     1, '1988-11-30', 4, 25000,  5000.00),
(5,  'zhaoliu',    '赵六',       '13800000005', 'zhaoliu@test.com',    2, '1997-03-08', 1, 500,    200.00),
(6,  'sunqi',      '孙七',       '13800000006', 'sunqi@test.com',      1, '1993-07-22', 3, 6200,   1200.00),
(7,  'zhouba',     '周八',       '13800000007', 'zhouba@test.com',     1, '1991-12-01', 2, 2800,   650.00),
(8,  'wujiu',      '吴九',       '13800000008', 'wujiu@test.com',      2, '1996-04-18', 1, 800,    350.00),
(9,  'zhengshi',   '郑十',       '13800000009', 'zhengshi@test.com',   1, '1989-09-25', 4, 30000,  6800.00),
(10, 'liuyi',      '刘一',       '13800000010', 'liuyi@test.com',      2, '1994-06-14', 3, 7500,   1300.00),
(11, 'chener',     '陈二',       '13800000011', 'chener@test.com',     1, '1990-02-28', 1, 200,    100.00),
(12, 'yangsan',    '杨三',       '13800000012', 'yangsan@test.com',    2, '1998-10-05', 2, 1800,   450.00),
(13, 'huangsi',    '黄四',       '13800000013', 'huangsi@test.com',    1, '1987-01-10', 5, 120000,  8888.00),
(14, 'linwu',      '林五',       '13800000014', 'linwu@test.com',      1, '1993-08-20', 1, 350,    150.00),
(15, 'heliu',      '何六',       '13800000015', 'heliu@test.com',      2, '1995-11-11', 3, 5200,   980.00),
(16, 'luoqi',      '罗七',       '13800000016', 'luoqi@test.com',      1, '1991-05-30', 2, 2200,   520.00),
(17, 'liangba',    '梁八',       '13800000017', 'liangba@test.com',    2, '1997-09-15', 1, 650,    280.00),
(18, 'songjiu',    '宋九',       '13800000018', 'songjiu@test.com',    1, '1988-04-22', 4, 28000,   5500.00),
(19, 'tangsan',    '唐三',       '13800000019', 'tangsan@test.com',    1, '1992-12-08', 2, 1500,   380.00),
(20, 'hanwu',      '韩五',       '13800000020', 'hanwu@test.com',      2, '1996-03-17', 3, 6800,   1100.00);

-- 收货地址（每个会员1-3条）
INSERT INTO `ums_address` (`member_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `is_default`, `tag`) VALUES
(1,  '管理员',     '13800000001', '北京市', '北京市',   '朝阳区', '建国路100号国贸大厦A座18层',  1, '公司'),
(2,  '张三',       '13800000002', '广东省', '深圳市',   '南山区', '科技园路88号创新大厦1202',     1, '公司'),
(2,  '张三',       '13800000002', '广东省', '深圳市',   '福田区', '莲花路200号天健名苑5栋301',    0, '家'),
(3,  '李四',       '13800000003', '上海市', '上海市',   '浦东新区', '张江高科技园区碧波路690号',    1, '公司'),
(3,  '李四',       '13800000003', '上海市', '上海市',   '闵行区', '七莘路3333号万科城市花园12号',  0, '家'),
(4,  '王五',       '13800000004', '浙江省', '杭州市',   '余杭区', '文一西路969号阿里巴巴西溪园区', 1, '公司'),
(5,  '赵六',       '13800000005', '江苏省', '南京市',   '鼓楼区', '汉中路1号金陵饭店',             1, '家'),
(6,  '孙七',       '13800000006', '四川省', '成都市',   '高新区', '天府大道中段688号国际人才城',   1, '公司'),
(7,  '周八',       '13800000007', '湖北省', '武汉市',   '洪山区', '珞喻路1037号华中科技大学',      1, '学校'),
(8,  '吴九',       '13800000008', '广东省', '广州市',   '天河区', '体育西路111号高德置地广场',     1, '公司'),
(9,  '郑十',       '13800000009', '北京市', '北京市',   '海淀区', '中关村大街1号中关村梦想实验室',   1, '公司'),
(10, '刘一',       '13800000010', '上海市', '上海市',   '静安区', '南京西路1266号恒隆广场',        1, '公司'),
(11, '陈二',       '13800000011', '广东省', '深圳市',   '宝安区', '新安街道翻身路138号',           1, '家'),
(12, '杨三',       '13800000012', '重庆市', '重庆市',   '渝中区', '解放碑民族路188号WFC',         1, '公司'),
(13, '黄四',       '13800000013', '浙江省', '杭州市',   '西湖区', '文三路478号华星时代广场',       1, '公司'),
(14, '林五',       '13800000014', '福建省', '厦门市',   '思明区', '环岛路188号曾厝垵文创村',       1, '家'),
(15, '何六',       '13800000015', '湖南省', '长沙市',   '岳麓区', '麓山南路932号岳麓书院旁',       1, '学校'),
(20, '韩五',       '13800000020', '陕西省', '西安市',   '雁塔区', '长安南路300号',                 1, '家'),
(20, '韩五',       '13800000020', '陕西省', '西安市',   '碑林区', '友谊东路120号',                 0, '公司');
