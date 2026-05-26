"""批量追加商品数据至 2000+ SPU"""
import mysql.connector, random, json

conn = mysql.connector.connect(
    host='127.0.0.1', port=43306, user='root', password='root123',
    database='mall_product', charset='utf8mb4', autocommit=False
)
cur = conn.cursor()

cur.execute('SELECT MAX(id) FROM pms_spu')
max_spu = cur.fetchone()[0] or 0
cur.execute('SELECT MAX(id) FROM pms_sku')
max_sku = cur.fetchone()[0] or 0
cur.execute('SELECT MAX(id) FROM pms_spu_image')
max_img = cur.fetchone()[0] or 0

cur.execute('SELECT id, name FROM pms_brand')
brands = [(r[0], r[1]) for r in cur.fetchall()]
cur.execute('SELECT id, name FROM pms_category')
cats = [(r[0], r[1]) for r in cur.fetchall()]

print(f"现有: {max_spu} SPU, {max_sku} SKU, {max_img} 图片, {len(brands)} 品牌, {len(cats)} 分类")

prefix = [
    "智能","便携","时尚","经典","舒适","奢华","极简","多功能","超值","新品",
    "限量","进口","有机","天然","纯棉","高弹","透气","轻盈","防水","抗菌",
    "高效","节能","静音","柔光","立体","原味","精致","优选","精选","特价",
    "无菌","护色","深层","温和","持久","速干","加厚","碳纤维","纳米","石墨烯",
    "臻品","高端","亲肤","环保","复古","迷你","超大","双层","折叠"
]

base_names = [
    "商品","产品","好物","优选","精品","爆款","热销款","人气款","口碑款","明星单品"
]
models = ["Pro","Max","Ultra","Lite","Plus","SE","X","S","","","","","2024款","2025新款","A+","尊享版","旗舰版"]

colors = ["深空黑","星光色","午夜色","银色","暗紫色","远峰蓝","石墨色","苍岭绿","玫瑰金","暮光橙",
          "薄荷绿","樱花粉","冰雾蓝","奶油白","经典黑","珍珠白","香槟金","波尔多红","深海蓝","月岩灰"]

spec_opts = [
    [("颜色", random.sample(colors, 4)), ("规格", ["标准款","升级款","旗舰款"])],
    [("容量", ["64GB","128GB","256GB","512GB"])],
    [("尺码", ["S","M","L","XL","2XL"])],
    [("尺寸", ["小号","中号","大号","加大号"])],
    [("规格", ["250g","500g","1kg","2kg","5kg"])],
    [("规格", ["30ml","50ml","100ml","150ml"])],
    [("版本", ["平装","精装","典藏版"])],
    [("材质", ["基础款","加强款","豪华款"])],
]

spu_id = max_spu + 1
sku_id = max_sku + 1
img_id = max_img + 1
target = 2200

while spu_id <= target:
    brand_id, brand_name = random.choice(brands)
    cat_id, cat_name = random.choice(cats)
    p = random.choice(prefix) if random.random() > 0.35 else ""
    b = random.choice(base_names)
    m = random.choice(models)
    parts = [x for x in [p, brand_name, b, m] if x]
    name = " ".join(parts).strip()[:80]

    seed = f"spu{spu_id:06d}"
    main_img = f"https://picsum.photos/seed/{seed}/400/400"
    desc = f"{name} | {brand_name}正品 | 品质保证 | 7天无理由 | 极速发货"
    sales = random.randint(100, 99999)

    cur.execute(
        "INSERT INTO pms_spu (id,spu_code,spu_name,category_id,brand_id,description,main_image,sales,status) VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s)",
        (spu_id, f"SPU-{spu_id:06d}", name, cat_id, brand_id, desc, main_img, sales, 1)
    )

    specs = random.choice(spec_opts)
    num_skus = random.randint(2, min(6, len(specs[0][1]) * (len(specs[1][1]) if len(specs) > 1 else 1)))
    s1n, s1v = specs[0]
    s2n, s2v = ("", [""]) if len(specs) == 1 else specs[1]

    sku_count = 0
    for sv1 in s1v:
        for sv2 in s2v:
            if sku_count >= num_skus:
                break
            sn = f"{name} {sv1} {sv2}"[:300] if sv2 else f"{name} {sv1}"[:300]
            sj = json.dumps({s1n: sv1, s2n: sv2}, ensure_ascii=False) if sv2 else json.dumps({s1n: sv1}, ensure_ascii=False)
            price = round(random.uniform(29, 19999), 0)
            cur.execute(
                "INSERT INTO pms_sku (id,spu_id,sku_code,sku_name,price,cost_price,market_price,specs,weight,main_image,status) VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)",
                (sku_id, spu_id, f"SKU-{sku_id:06d}", sn, price, round(price*0.45,2), round(price*1.35,0), sj, round(random.uniform(30,8000),0), main_img, 1)
            )
            sku_id += 1
            sku_count += 1
        if sku_count >= num_skus:
            break

    for i in range(random.randint(3, 6)):
        cur.execute(
            "INSERT INTO pms_spu_image (id,spu_id,image_url,is_main,sort_order) VALUES (%s,%s,%s,%s,%s)",
            (img_id, spu_id, f"https://picsum.photos/seed/{seed}-{i}/400/400", i==0, i)
        )
        img_id += 1

    spu_id += 1

    if spu_id % 500 == 0:
        conn.commit()
        print(f"  进度: {spu_id} SPU, {sku_id} SKU, {img_id} 图片")

conn.commit()
conn.close()
print(f"商品生成完成! 最终: {spu_id-1} SPU, {sku_id-1} SKU, {img_id-1} 图片")

# 库存补充
inv_conn = mysql.connector.connect(
    host='127.0.0.1', port=43306, user='root', password='root123',
    database='mall_inventory', charset='utf8mb4'
)
inv_cur = inv_conn.cursor()

prod_conn = mysql.connector.connect(
    host='127.0.0.1', port=43306, user='root', password='root123',
    database='mall_product', charset='utf8mb4'
)
prod_cur = prod_conn.cursor()
prod_cur.execute("SELECT id, sku_code FROM pms_sku WHERE id NOT IN (SELECT sku_id FROM mall_inventory.inv_stock)")
missing = prod_cur.fetchall()
prod_cur.close()
prod_conn.close()

print(f"需要补充库存的SKU: {len(missing)}")
batch = []
for sid, scode in missing:
    total = random.randint(100, 8000)
    batch.append((sid, scode, 1, total, total, 0, 0, 10, 0))

for i in range(0, len(batch), 500):
    chunk = batch[i:i+500]
    inv_cur.executemany(
        "INSERT INTO inv_stock (sku_id,sku_code,warehouse_id,total_stock,available_stock,locked_stock,frozen_stock,min_stock,version) VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s)",
        chunk
    )
    inv_conn.commit()

inv_cur.close()
inv_conn.close()
print("库存补充完成!")
