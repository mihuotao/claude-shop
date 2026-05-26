-- ==================== 批量商品数据 + 图片 + 库存 ====================
USE mall_product;
SET NAMES utf8mb4;

-- 1. 补充品牌数据
INSERT IGNORE INTO pms_brand (id, name, logo, initial) VALUES
(11, '优衣库', 'https://picsum.photos/seed/brand-uniqlo/100/100', 'U'),
(12, '小米', 'https://picsum.photos/seed/brand-xiaomi/100/100', 'X'),
(13, '戴尔', 'https://picsum.photos/seed/brand-dell/100/100', 'D'),
(14, '三星', 'https://picsum.photos/seed/brand-samsung/100/100', 'S'),
(15, '索尼', 'https://picsum.photos/seed/brand-sony/100/100', 'S'),
(16, '宝洁', 'https://picsum.photos/seed/brand-pg/100/100', 'P'),
(17, '欧莱雅', 'https://picsum.photos/seed/brand-loreal/100/100', 'O'),
(18, '百事', 'https://picsum.photos/seed/brand-pepsi/100/100', 'B'),
(19, '蒙牛', 'https://picsum.photos/seed/brand-mengniu/100/100', 'M'),
(20, '良品铺子', 'https://picsum.photos/seed/brand-lppz/100/100', 'L');

-- 2. 补充分类数据
INSERT IGNORE INTO pms_category (id, parent_id, name, level, sort_order, icon) VALUES
-- 一级分类
(30, 0, '家用电器', 1, 4, 'https://picsum.photos/seed/cat-appliance/60/60'),
(31, 0, '生鲜食品', 1, 5, 'https://picsum.photos/seed/cat-food/60/60'),
(32, 0, '个护清洁', 1, 6, 'https://picsum.photos/seed/cat-care/60/60'),
(33, 0, '运动户外', 1, 7, 'https://picsum.photos/seed/cat-sport/60/60'),
(34, 0, '图书文娱', 1, 8, 'https://picsum.photos/seed/cat-book/60/60'),
-- 手机通讯二级
(35, 1, '游戏手机', 2, 3, NULL),
(36, 1, '老年手机', 2, 4, NULL),
-- 电脑办公二级
(37, 2, '平板电脑', 2, 4, NULL),
(38, 2, '打印机', 2, 5, NULL),
-- 家用电器二级
(39, 30, '空调', 2, 1, NULL),
(40, 30, '洗衣机', 2, 2, NULL),
(41, 30, '冰箱', 2, 3, NULL),
(42, 30, '厨房小电', 2, 4, NULL),
-- 生鲜食品二级
(43, 31, '水果', 2, 1, NULL),
(44, 31, '蔬菜', 2, 2, NULL),
(45, 31, '肉禽蛋品', 2, 3, NULL),
(46, 31, '乳制品', 2, 4, NULL),
-- 个护清洁二级
(47, 32, '面部护肤', 2, 1, NULL),
(48, 32, '洗发护发', 2, 2, NULL),
(49, 32, '口腔护理', 2, 3, NULL),
-- 运动户外二级
(50, 33, '跑步鞋', 2, 1, NULL),
(51, 33, '运动服饰', 2, 2, NULL),
(52, 33, '健身器材', 2, 3, NULL),
-- 图书文娱二级
(53, 34, '小说', 2, 1, NULL),
(54, 34, '计算机', 2, 2, NULL),
(55, 34, '少儿', 2, 3, NULL);

-- 3. 批量 SPU 商品（含主图）
INSERT IGNORE INTO pms_spu (id, spu_code, spu_name, category_id, brand_id, description, main_image, sales, status) VALUES
-- 手机通讯 (cat 1)
(101, 'SPU-IP15PM', 'iPhone 15 Pro Max 256GB', 1, 1, 'A17 Pro 芯片 | 钛金属设计 | 4800万像素主摄 | USB-C 接口 | 5倍光学变焦', 'https://picsum.photos/seed/iphone15pm/400/400', 15680, 1),
(102, 'SPU-MATE60P', '华为 Mate 60 Pro 512GB', 1, 2, '麒麟 9000S | 卫星通话 | 昆仑玻璃 | 5000万像素超感知 | 88W 超级快充', 'https://picsum.photos/seed/mate60p/400/400', 12350, 1),
(103, 'SPU-MI14P', '小米 14 Pro 256GB', 1, 12, '骁龙 8 Gen 3 | 徕卡光学镜头 | 120W 秒充 | 2K LTPO 屏幕 | IP68 防水', 'https://picsum.photos/seed/mi14p/400/400', 8920, 1),
(104, 'SPU-SAMS24U', '三星 Galaxy S24 Ultra', 1, 14, '骁龙 8 Gen 3 | 钛金属边框 | 2亿像素 | S Pen | Galaxy AI', 'https://picsum.photos/seed/sams24u/400/400', 6780, 1),
(105, 'SPU-REDNOTE13', 'Redmi Note 13 Pro+ 5G', 1, 12, '2亿像素 | 120W 快充 | 1.5K 屏幕 | IP68 | 天玑 7200-Ultra', 'https://picsum.photos/seed/note13p/400/400', 21300, 1),
(106, 'SPU-ONEPLUS12', '一加 12 旗舰手机', 1, 2, '骁龙 8 Gen 3 | 哈苏影像 | 2K 东方屏 | 5400mAh | 100W 闪充', 'https://picsum.photos/seed/oneplus12/400/400', 5670, 1),

-- 电脑办公 (cat 2)
(107, 'SPU-MACBPRO', 'MacBook Pro 14英寸 M3 Pro', 2, 1, 'Apple M3 Pro 芯片 | 18GB 内存 | 512GB SSD | Liquid Retina XDR | 长达17小时续航', 'https://picsum.photos/seed/macbpro14/400/400', 8900, 1),
(108, 'SPU-MATEBOOK', '华为 MateBook X Pro 2024', 2, 2, 'Intel Ultra 7 | 3.1K OLED 触摸屏 | 16GB+1TB | 轻薄金属机身 | 超级终端', 'https://picsum.photos/seed/matebookx/400/400', 4560, 1),
(109, 'SPU-THINKPAD', 'ThinkPad X1 Carbon Gen 12', 2, 3, 'Intel Ultra 9 | 14英寸 2.8K OLED | 32GB+1TB | 军工级品质 | 仅1.09kg', 'https://picsum.photos/seed/thinkpadx1/400/400', 2340, 1),
(110, 'SPU-DELLXPS', '戴尔 XPS 16 9640', 2, 13, 'Intel Core Ultra 9 | 16.3英寸 4K OLED | RTX 4070 | 64GB RAM', 'https://picsum.photos/seed/dellxps16/400/400', 1890, 1),
(111, 'SPU-IPADPRO', 'iPad Pro M4 13英寸', 2, 1, 'M4 芯片 | Ultra Retina XDR | 双层OLED | Apple Pencil Pro | 轻薄极致', 'https://picsum.photos/seed/ipadpro13/400/400', 11200, 1),
(112, 'SPU-MIPAD', '小米平板 6S Pro 12.4', 37, 12, '骁龙 8 Gen 2 | 3K 144Hz | 10000mAh | 120W 快充 | 金属一体机身', 'https://picsum.photos/seed/mipad6s/400/400', 7800, 1),

-- 鞋靴箱包 (cat 3)
(113, 'SPU-NIKEDUNK', 'Nike Dunk Low Retro 熊猫配色', 3, 5, '经典复古篮球鞋 | 黑白撞色 | 皮革鞋面 | 耐磨橡胶外底 | 舒适缓震', 'https://picsum.photos/seed/nikedunk/400/400', 23400, 1),
(114, 'SPU-AJ1HIGH', 'Air Jordan 1 High OG 芝加哥', 3, 5, '传奇复刻 | 红白黑经典配色 | 头层牛皮 | Air Sole 气垫 | 收藏级', 'https://picsum.photos/seed/aj1chi/400/400', 18900, 1),
(115, 'SPU-ADIDASU', 'Adidas Ultraboost Light 跑鞋', 50, 6, 'Light BOOST 中底科技 | Primeknit+ 编织鞋面 | Continental 橡胶外底 | 轻盈回弹', 'https://picsum.photos/seed/adidasub/400/400', 13400, 1),
(116, 'SPU-SAMANTHA', 'Samantha Vega 女士手提包', 3, 4, '轻奢设计 | 二层牛皮 | 荔枝纹纹理 | 多隔层收纳 | 百搭通勤款', 'https://picsum.photos/seed/samvega/400/400', 8900, 1),
(117, 'SPU-NEWBL530', 'New Balance 530 复古跑鞋', 50, 5, '经典复古老爹鞋 | ABZORB 缓震 | 网面+皮革拼接 | 百搭银色', 'https://picsum.photos/seed/nb530/400/400', 16700, 1),
(118, 'SPU-SPORTBAG', '安德玛 UA 训练行李包', 51, 6, '防水耐磨 | 大容量主仓 | 独立鞋仓 | 可调节肩带 | 干湿分离', 'https://picsum.photos/seed/uabag/400/400', 5600, 1),

-- 家居用品 (cat 4)
(119, 'SPU-MUJIPILL', 'MUJI 无印良品 凝胶记忆枕', 4, 4, '凝胶凉感层 | 慢回弹记忆棉 | 人体工学曲线 | 透气抗菌枕套', 'https://picsum.photos/seed/mujipill/400/400', 12300, 1),
(120, 'SPU-IKEADESK', '宜家 BEKANT 升降办公桌', 4, 4, '电动升降 | 160x80cm | 白橡木贴面 | 承重70kg | 北欧简约风', 'https://picsum.photos/seed/bekant/400/400', 4500, 1),
(121, 'SPU-TEMPUR', 'Tempur 感温枕 千禧款', 4, 4, 'NASA认证记忆棉 | 感温塑形 | 颈椎支撑 | 防螨面料 | 10年质保', 'https://picsum.photos/seed/tempur/400/400', 3200, 1),
(122, 'SPU-SOFTTOWEL', '洁丽雅 新疆长绒棉浴巾套装', 4, 16, '100%新疆长绒棉 | 600GSM厚实 | 瞬吸速干 | A类婴幼儿标准 | 3条装', 'https://picsum.photos/seed/softtowel/400/400', 25600, 1),

-- 美妆个护 (cat 5)
(123, 'SPU-LCLCOME', '兰蔻 小黑瓶精华肌底液 50ml', 47, 17, '二裂酵母精华 | 修护肌肤屏障 | 提亮肤色 | 细致毛孔 | 所有肤质适用', 'https://picsum.photos/seed/lancome/400/400', 22100, 1),
(124, 'SPU-ESTLAUD', '雅诗兰黛 DW持妆粉底液 30ml', 47, 17, '24小时持妆 | 控油遮瑕 | SPF10防晒 | 哑光妆效 | 油皮亲妈', 'https://picsum.photos/seed/estlauder/400/400', 18900, 1),
(125, 'SPU-CHANELNO5', '香奈儿 N°5 经典香水 100ml', 47, 17, '格拉斯茉莉 | 五月玫瑰 | 依兰依兰 | 醛香花香调 | 永恒经典', 'https://picsum.photos/seed/chanel5/400/400', 15600, 1),
(126, 'SPU-SKII', 'SK-II 神仙水 230ml', 47, 4, 'PITERA 经典酵母精华 | 调理皮脂 | 提亮肤色 | 细致毛孔 | 晶莹剔透', 'https://picsum.photos/seed/skii/400/400', 19800, 1),
(127, 'SPU-COLGATE', '高露洁 360°电动牙刷 Pro', 49, 16, '声波震动 40000次/分钟 | 5种清洁模式 | IPX7防水 | 续航30天 | USB-C', 'https://picsum.photos/seed/colgatep/400/400', 8900, 1),

-- 食品 (cat group)
(128, 'SPU-SANSHILI', '三只松鼠 每日坚果礼盒 750g', 7, 20, '6种坚果+3种果干 | 科学配比 | 独立小包 | 新鲜锁鲜 | 30袋装', 'https://picsum.photos/seed/3squirrel/400/400', 56700, 1),
(129, 'SPU-MENGNIU', '蒙牛 特仑苏纯牛奶 250ml*24盒', 46, 19, '3.6g优质乳蛋白 | 进口苜蓿草饲 | 北纬40°黄金奶源 | 有机认证', 'https://picsum.photos/seed/mengniu/400/400', 78300, 1),
(130, 'SPU-FRUITBOX', '佳沛 新西兰阳光金果 12粒装', 43, 20, 'Zespri认证 | 单果90-110g | 维C丰富 | 甜蜜多汁 | 即食猕猴桃', 'https://picsum.photos/seed/zespri/400/400', 34500, 1),
(131, 'SPU-BEEF', '澳洲和牛 M9+ 西冷牛排 300g', 45, 20, '谷饲450天 | M9+大理石纹 | 真空锁鲜 | 原切无腌制 | 黄油煎制推荐', 'https://picsum.photos/seed/wagyubeef/400/400', 21300, 1),
(132, 'SPU-SWEETCH', '智利进口5J车厘子 2J级 2斤装', 43, 20, '空运直达 | 果径28-30mm | 甜度18°+ | 硬脆多汁 | 顺丰冷链', 'https://picsum.photos/seed/cherry/400/400', 28900, 1),

-- 家用电器 (cat 30)
(133, 'SPU-MIJIAC', '米家互联网空调 1.5匹 新一级能效', 39, 12, '全直流变频 | 新一级能效 | 自清洁 | 智能WiFi | 30秒速冷', 'https://picsum.photos/seed/mijiac/400/400', 8900, 1),
(134, 'SPU-SIEMENSWM', '西门子 iQ500 10kg 洗烘一体机', 40, 6, '智能投放 | 蒸汽除菌 | 3D立体烘干 | 1200转/分 | A+++能效', 'https://picsum.photos/seed/siemenswm/400/400', 3400, 1),
(135, 'SPU-HAIERFR', '海尔 双变频 十字对开门冰箱 500L', 41, 9, '风冷无霜 | 双变频节能 | 干湿分储 | DEO净味 | 智能温控', 'https://picsum.photos/seed/haierfr/400/400', 4500, 1),
(136, 'SPU-JOYOUNG', '九阳 全自动破壁机 P558', 42, 9, '3.5万转/分 | 低音降噪 | 24小时预约 | 一机多用 | 免手洗', 'https://picsum.photos/seed/joyoung/400/400', 12300, 1),

-- 图书文娱 (cat 34)
(137, 'SPU-SANITI', '三体 全集（全3册）刘慈欣', 53, 5, '雨果奖获奖作品 | 地球往事+黑暗森林+死神永生 | 中国科幻巅峰之作', 'https://picsum.photos/seed/3body/400/400', 56700, 1),
(138, 'SPU-CSBOOK', '深入理解计算机系统（原书第3版）', 54, 5, 'CS:APP | CMU经典教材 | 计算机科学必读 | 程序员修炼之道', 'https://picsum.photos/seed/csapp/400/400', 8900, 1),
(139, 'SPU-PICBOOK', '好饿的毛毛虫 精装绘本', 55, 5, '艾瑞·卡尔经典 | 认知启蒙 | 洞洞书设计 | 0-3岁宝宝必读 | 全球畅销', 'https://picsum.photos/seed/caterpillar/400/400', 23400, 1),

-- 运动户外补充
(140, 'SPU-LULULEMON', 'Lululemon Align 高腰瑜伽裤', 51, 6, 'Nulu面料 | 轻盈裸感 | 四面弹力 | 吸汗速干 | 亚洲版型', 'https://picsum.photos/seed/lulualign/400/400', 14500, 1),
(141, 'SPU-DUMBBELL', 'PROIRON 可调节哑铃套装 20kg*2', 52, 5, '快速换重 | 2.5-20kg | 防滑握把 | 静音设计 | 占地仅0.25m²', 'https://picsum.photos/seed/proiron/400/400', 6700, 1);
