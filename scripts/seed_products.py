#!/usr/bin/env python
# 批量生成 2000 个商品数据（本地生成占位图 + SKU + 库存）
import json
import random
import struct
import zlib
from pathlib import Path

import mysql.connector

DB_HOST = '127.0.0.1'
DB_PORT = 43306
DB_USER = 'root'
DB_PASS = 'root123'

TARGET_SPU_COUNT = 2000

BASE_DIR = Path(__file__).resolve().parent
IMAGE_DIR = BASE_DIR.parent / 'mall-ui' / 'public' / 'images' / 'products'
IMAGE_DIR.mkdir(parents=True, exist_ok=True)
FALLBACK_IMAGE = IMAGE_DIR / 'fallback.jpg'

# 每种分类对应的主题色（用于生成占位图）
CATEGORY_COLORS = {
    "手机": (40, 120, 200), "电脑": (80, 80, 80), "笔记本": (60, 60, 100),
    "平板": (100, 140, 200), "耳机": (50, 50, 50), "手表": (180, 150, 100),
    "家电": (200, 100, 50), "空调": (60, 140, 200), "冰箱": (40, 160, 200),
    "洗衣机": (60, 120, 180), "运动鞋": (200, 80, 60), "男装": (60, 80, 120),
    "女装": (200, 100, 140), "箱包": (160, 100, 60), "食品": (220, 120, 40),
    "生鲜": (60, 180, 80), "美妆": (220, 80, 120), "护肤": (200, 140, 160),
    "运动": (80, 180, 80), "图书": (100, 80, 60), "服饰": (120, 80, 140),
    "家居": (140, 100, 60), "水果": (220, 80, 60), "蔬菜": (60, 180, 60),
    "肉禽": (180, 80, 80), "乳制": (200, 200, 220), "健身": (100, 100, 100),
    "口腔": (60, 160, 200), "洗发": (80, 140, 180),
}

def png_placeholder(file_path, color, label, size=300):
    """生成纯色 PNG 占位图（无需 Pillow 依赖）"""
    w, h = size, size
    r, g, b = color
    # 创建一个简单的 PNG 文件
    raw = b''
    for y in range(h):
        row = b'\x00'  # filter byte
        for x in range(w):
            # 渐变效果：中心亮点
            dx, dy = x - w // 2, y - h // 2
            dist = (dx * dx + dy * dy) / ((w // 2) * (h // 2))
            factor = max(0.5, 1.0 - dist * 0.5)
            row += bytes([min(255, int(r * factor)),
                          min(255, int(g * factor)),
                          min(255, int(b * factor)), 255])
        raw += row

    def make_chunk(chunk_type, data):
        c = chunk_type + data
        return struct.pack('>I', len(data)) + c + struct.pack('>I', zlib.crc32(c) & 0xffffffff)

    ihdr = struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)  # 8-bit RGBA
    idat = zlib.compress(raw)

    png = b'\x89PNG\r\n\x1a\n'
    png += make_chunk(b'IHDR', ihdr)
    png += make_chunk(b'IDAT', idat)
    png += make_chunk(b'IEND', b'')

    with open(file_path, 'wb') as f:
        f.write(png)

def ensure_fallback_image():
    if FALLBACK_IMAGE.exists():
        return
    png_placeholder(FALLBACK_IMAGE, (200, 200, 200), "Fallback")

conn = mysql.connector.connect(
    host=DB_HOST, port=DB_PORT, user=DB_USER, password=DB_PASS,
    database='mall_product', charset='utf8mb4'
)
cur = conn.cursor()

def get_max_id(table):
    cur.execute(f"SELECT IFNULL(MAX(id), 0) FROM {table}")
    return int(cur.fetchone()[0])

def generate_image(keyword, file_path):
    if file_path.exists():
        return
    color = (180, 180, 180)
    for cat_key, cat_color in CATEGORY_COLORS.items():
        if cat_key in keyword:
            color = cat_color
            break
    # 根据关键字哈希得到细微偏移，使同分类图片也有变化
    off = (hash(keyword) % 40) - 20
    color = (max(0, min(255, color[0] + off)),
             max(0, min(255, color[1] + off)),
             max(0, min(255, color[2] + off)))
    png_placeholder(file_path, color, keyword)

def keyword_for_category(cat_name):
    mapping = {
        "手机": "smartphone",
        "电脑": "laptop",
        "笔记本": "laptop",
        "平板": "tablet",
        "耳机": "headphones",
        "手表": "smartwatch",
        "家电": "home appliance",
        "空调": "air conditioner",
        "冰箱": "refrigerator",
        "洗衣机": "washing machine",
        "运动鞋": "sneakers",
        "男装": "mens clothing",
        "女装": "womens clothing",
        "箱包": "bag",
        "食品": "snack",
        "生鲜": "fresh food",
        "美妆": "cosmetics",
        "护肤": "skincare",
        "运动": "fitness",
        "图书": "books",
    }
    for key, val in mapping.items():
        if key in cat_name:
            return val
    return "product"

ensure_fallback_image()

# 获取分类和品牌
cur.execute('SELECT id, parent_id, name, level FROM pms_category')
cats = [(r[0], r[1], r[2], r[3]) for r in cur.fetchall()]
cur.execute('SELECT id, name FROM pms_brand')
brands = [(r[0], r[1]) for r in cur.fetchall()]

# 只选叶子分类（无子分类的分类）
cat_parent_set = set(c[1] for c in cats if c[1] > 0)
leaf_cats = [c for c in cats if c[0] not in cat_parent_set]
if not leaf_cats:
    leaf_cats = cats

print(f"总分类: {len(cats)}, 叶子分类: {len(leaf_cats)}, 品牌: {len(brands)}")

prefix_pool = [
    "智能", "便携", "时尚", "经典", "舒适", "奢华", "极简", "多功能", "超值", "新品",
    "限量", "进口", "有机", "天然", "纯棉", "高弹", "透气", "轻盈", "防水", "抗菌",
    "高效", "节能", "静音", "柔光", "立体", "原味", "精致", "优选", "精选", "特价",
    "无菌", "护色", "深层", "温和", "持久", "速干", "加厚", "碳纤维", "纳米", "石墨烯"
]

product_bases = {
    "手机": ["智能手机", "5G手机", "拍照手机", "游戏手机", "商务手机", "旗舰手机"],
    "电脑": ["笔记本电脑", "台式电脑", "一体机", "迷你主机", "工作站"],
    "平板": ["平板电脑", "学习平板", "办公平板", "儿童平板"],
    "鞋": ["运动鞋", "休闲鞋", "板鞋", "篮球鞋", "跑鞋", "帆布鞋", "高跟鞋", "平底鞋", "拖鞋", "凉鞋"],
    "包": ["双肩包", "单肩包", "手提包", "斜挎包", "钱包", "旅行箱", "公文包", "腰包"],
    "家居": ["四件套", "枕头", "被子", "床垫", "沙发垫", "桌布", "窗帘", "收纳盒", "台灯", "衣架", "地毯", "抱枕"],
    "美妆": ["粉底液", "口红", "眼影盘", "腮红", "眉笔", "卸妆水", "面膜", "精华液", "乳液", "防晒霜", "眼霜", "遮瑕膏"],
    "食品": ["坚果", "饼干", "巧克力", "糖果", "薯片", "肉干", "果脯", "糕点", "方便面", "调味料", "蜂蜜", "茶叶"],
    "家电": ["电饭煲", "微波炉", "烤箱", "豆浆机", "榨汁机", "吸尘器", "加湿器", "电风扇", "取暖器", "净水器", "咖啡机", "空气炸锅"],
    "运动": ["瑜伽垫", "哑铃", "跳绳", "拉力带", "护膝", "泳镜", "运动水壶", "臂包", "手套", "帽子", "健身球", "泡沫轴"],
    "图书": ["小说", "散文集", "漫画", "教材", "工具书", "画册", "杂志", "字帖", "绘本", "百科全书"],
    "护肤": ["洗面奶", "爽肤水", "面霜", "眼霜", "精华", "隔离霜", "BB霜", "护手霜"],
    "洗发": ["洗发水", "护发素", "发膜", "精油", "弹力素", "染发膏"],
    "口腔": ["牙膏", "牙刷", "漱口水", "牙线", "冲牙器"],
    "水果": ["苹果", "橙子", "香蕉", "葡萄", "草莓", "猕猴桃", "蓝莓", "芒果", "榴莲", "火龙果"],
    "蔬菜": ["西红柿", "黄瓜", "生菜", "菠菜", "西兰花", "胡萝卜", "土豆", "茄子", "白菜", "芹菜"],
    "肉禽": ["牛排", "鸡胸肉", "猪肋排", "羊腿", "虾仁", "三文鱼", "蟹棒", "鸭肉"],
    "乳制": ["纯牛奶", "酸奶", "奶酪", "黄油", "炼乳", "冰淇淋"],
    "健身": ["跑步机", "动感单车", "椭圆机", "划船机", "综合训练器"],
    "服饰": ["T恤", "卫衣", "衬衫", "夹克", "风衣", "羽绒服", "牛仔裤", "休闲裤", "短裤", "连衣裙"],
}

colors = [
    "深空黑", "星光色", "午夜色", "银色", "暗紫色", "远峰蓝", "石墨色", "苍岭绿", "玫瑰金", "暮光橙",
    "薄荷绿", "樱花粉", "冰雾蓝", "奶油白", "经典黑", "珍珠白", "香槟金", "波尔多红", "深海蓝", "月岩灰",
    "赤霞橘", "墨绿", "藏青", "酒红", "卡其", "驼色", "姜黄", "雾霾蓝", "奶咖", "烟灰"
]
storages = ["64GB", "128GB", "256GB", "512GB", "1TB"]
sizes_cloth = ["S", "M", "L", "XL", "2XL", "3XL"]
sizes_shoe = ["36", "37", "38", "39", "40", "41", "42", "43", "44", "45"]

def get_specs(cat_name):
    n = cat_name
    if "手机" in n or "平板" in n:
        return [("颜色", random.sample(colors, min(4, len(colors)))),
                ("容量", storages[:4])]
    if "鞋" in n:
        return [("颜色", colors[4:10]), ("尺码", sizes_shoe)]
    if "服饰" in n or "运动" in n:
        return [("颜色", colors[8:16]), ("尺码", sizes_cloth)]
    if "家居" in n or "家电" in n:
        return [("颜色", colors[12:18]), ("规格", ["标准款", "升级款", "旗舰款"])]
    if "美妆" in n or "护肤" in n:
        return [("规格", ["30ml", "50ml", "100ml", "150ml"])]
    if "食品" in n or "水果" in n or "蔬菜" in n or "肉禽" in n or "乳制" in n:
        return [("规格", ["250g", "500g", "1kg", "2kg", "5kg"])]
    if "包" in n:
        return [("颜色", colors[14:20]), ("尺码", ["小号", "中号", "大号"])]
    if "电脑" in n:
        return [("配置", ["8GB+256GB", "16GB+512GB", "32GB+1TB", "64GB+2TB"])]
    if "图书" in n:
        return [("版本", ["平装", "精装", "典藏版"])]
    return [("规格", ["基础版", "标准版", "高级版", "旗舰版"])]

def localize_existing_images():
    cur.execute("SELECT id, spu_name, main_image FROM pms_spu WHERE main_image IS NULL OR main_image LIKE 'http%'")
    rows = cur.fetchall()
    if not rows:
        return
    print(f"准备本地化 {len(rows)} 个已有商品图片...")
    for spu_id, spu_name, _ in rows:
        keyword = keyword_for_category(spu_name)
        img_name = f"spu-{spu_id}.jpg"
        file_path = IMAGE_DIR / img_name
        local_url = f"/images/products/{img_name}"
        generate_image(keyword, file_path)
        cur.execute("UPDATE pms_spu SET main_image = %s WHERE id = %s", (local_url, spu_id))
        cur.execute("UPDATE pms_sku SET main_image = %s WHERE spu_id = %s", (local_url, spu_id))
        cur.execute("UPDATE pms_spu_image SET image_url = %s WHERE spu_id = %s", (local_url, spu_id))
    conn.commit()

localize_existing_images()

spu_id = get_max_id('pms_spu') + 1
sku_id = get_max_id('pms_sku') + 1
img_id = get_max_id('pms_spu_image') + 1

batch_spu = []
batch_sku = []
batch_images = []
batch_stock = []

print(f"开始生成新增 SPU: {TARGET_SPU_COUNT}")
generated = 0

while generated < TARGET_SPU_COUNT:
    cat_id, parent_id, cat_name, level = random.choice(leaf_cats)

    base_names = []
    for key, names in product_bases.items():
        if key in cat_name:
            base_names = names
            break
    if not base_names:
        base_names = ["商品"]

    specs_list = get_specs(cat_name)
    brand_id, brand_name = random.choice(brands)
    prefix = random.choice(prefix_pool) if random.random() > 0.35 else ""
    base = random.choice(base_names)
    model = random.choice(["Pro", "Max", "Ultra", "Lite", "Plus", "SE", "X", "S", "", "", "", ""])
    parts = [p for p in [prefix, brand_name, base, model] if p]
    name = " ".join(parts).strip()
    if len(name) > 80:
        name = name[:77] + "..."

    spu_code = f"SPU-{spu_id:06d}"
    img_name = f"spu-{spu_id}.jpg"
    main_img = f"/images/products/{img_name}"

    keyword = keyword_for_category(cat_name)
    file_path = IMAGE_DIR / img_name
    generate_image(keyword, file_path)

    desc = f"{name} | {brand_name}官方正品 | 品质保证 | 全国联保 | 极速发货 | 7天无理由退换"
    sales = random.randint(100, 80000)

    batch_spu.append((spu_id, spu_code, name, cat_id, brand_id, desc, main_img, sales, 1))

    num_skus = random.randint(2, min(8, len(specs_list[0][1]) * (len(specs_list[1][1]) if len(specs_list) > 1 else 1)))
    spec1_name, spec1_vals = specs_list[0]
    spec2_name, spec2_vals = ("", [""]) if len(specs_list) == 1 else specs_list[1]

    sku_count = 0
    for sv1 in spec1_vals:
        for sv2 in spec2_vals:
            if sku_count >= num_skus:
                break
            sku_code = f"SKU-{sku_id:06d}"
            if sv2:
                sku_name = f"{name} {sv1} {sv2}"[:300]
                specs_json = json.dumps({spec1_name: sv1, spec2_name: sv2}, ensure_ascii=False)
            else:
                sku_name = f"{name} {sv1}"[:300]
                specs_json = json.dumps({spec1_name: sv1}, ensure_ascii=False)

            price = round(random.uniform(19, 9999), 0)
            cost = round(price * random.uniform(0.3, 0.7), 2)
            market = round(price * random.uniform(1.1, 1.6), 0)
            weight = round(random.uniform(30, 8000), 0)

            batch_sku.append((sku_id, spu_id, sku_code, sku_name, price, cost, market, specs_json, weight, main_img, 1))
            total_stock = random.randint(50, 8000)
            min_stock = random.randint(5, 50)
            batch_stock.append((sku_id, sku_code, total_stock, total_stock, 0, 0, min_stock, 1))
            sku_id += 1
            sku_count += 1
        if sku_count >= num_skus:
            break

    batch_images.append((img_id, spu_id, main_img, 1, 0))
    img_id += 1

    spu_id += 1
    generated += 1
    if generated % 200 == 0:
        print(f"  已生成 {generated} / {TARGET_SPU_COUNT} 个SPU...")

print(f"共计: {len(batch_spu)} SPU, {len(batch_sku)} SKU, {len(batch_images)} 图片, {len(batch_stock)} 库存")

print("插入 SPU...")
for i in range(0, len(batch_spu), 300):
    chunk = batch_spu[i:i+300]
    cur.executemany(
        "INSERT IGNORE INTO pms_spu (id,spu_code,spu_name,category_id,brand_id,description,main_image,sales,status) VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s)",
        chunk
    )
    conn.commit()

print("插入 SKU...")
for i in range(0, len(batch_sku), 500):
    chunk = batch_sku[i:i+500]
    cur.executemany(
        "INSERT IGNORE INTO pms_sku (id,spu_id,sku_code,sku_name,price,cost_price,market_price,specs,weight,main_image,status) VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)",
        chunk
    )
    conn.commit()

print("插入图片...")
for i in range(0, len(batch_images), 500):
    chunk = batch_images[i:i+500]
    cur.executemany(
        "INSERT IGNORE INTO pms_spu_image (id,spu_id,image_url,is_main,sort_order) VALUES (%s,%s,%s,%s,%s)",
        chunk
    )
    conn.commit()

print("插入库存...")
inv_conn = mysql.connector.connect(
    host=DB_HOST, port=DB_PORT, user=DB_USER, password=DB_PASS,
    database='mall_inventory', charset='utf8mb4'
)
inv_cur = inv_conn.cursor()
for i in range(0, len(batch_stock), 500):
    chunk = batch_stock[i:i+500]
    inv_cur.executemany(
        "INSERT IGNORE INTO inv_stock (sku_id,sku_code,total_stock,available_stock,locked_stock,frozen_stock,min_stock,warehouse_id) VALUES (%s,%s,%s,%s,%s,%s,%s,%s)",
        chunk
    )
    inv_conn.commit()
inv_cur.close()
inv_conn.close()

conn.close()
print(f"\n完成! 新增 {len(batch_spu)} 个SPU商品, {len(batch_sku)} 个SKU, {len(batch_images)} 张图片, {len(batch_stock)} 条库存")
