# My-Mall 本地开发指南

## 环境准备

```bash
# 1. 启动中间件
cd docker && docker-compose up -d

# 2. 验证中间件
docker ps  # 确认 mysql, redis, rabbitmq, elasticsearch, nacos, sentinel 全部运行中
```

## 项目结构

```
My-mall/
├── pom.xml                    # 父 POM（BOM 依赖管理）
├── mall-common/               # 公共模块（工具类、配置、切面）
├── mall-gateway/              # API 网关（Spring Cloud Gateway）
├── mall-auth/                 # 认证服务（JWT + Redis）
├── mall-user/                 # 用户服务
├── mall-product/              # 商品服务
├── mall-inventory/            # 库存服务
├── mall-order/                # 订单服务
├── mall-payment/              # 支付服务
├── mall-coupon/               # 优惠券服务
├── mall-seckill/              # 秒杀服务
├── mall-search/               # 搜索服务（Elasticsearch）
├── mall-ui/                   # 前端（Vue3 + Element Plus）
├── docker/                    # Docker Compose + 初始化脚本
└── docs/                      # 项目文档
```

## 各模块端口

| 模块 | 端口 | 说明 |
|------|------|------|
| mall-gateway | 8080 | 统一入口 |
| mall-auth | 8081 | 认证鉴权 |
| mall-user | 8082 | 用户管理 |
| mall-product | 8083 | 商品管理 |
| mall-inventory | 8084 | 库存管理 |
| mall-order | 8085 | 订单管理 |
| mall-payment | 8086 | 支付管理 |
| mall-coupon | 8087 | 优惠券管理 |
| mall-seckill | 8088 | 秒杀管理 |
| mall-search | 8089 | 搜索服务 |

## 常用命令

```bash
# 编译全部模块（跳过测试）
mvn clean install -DskipTests

# 编译单个模块
mvn clean install -DskipTests -pl mall-common

# 运行单个模块
mvn spring-boot:run -pl mall-gateway

# 前端开发
cd mall-ui && npm run dev

# 前端类型检查
cd mall-ui && npm run build
```

## 数据库

每个微服务独立数据库，共 8 个库：
- `mall_user` — 用户
- `mall_product` — 商品
- `mall_inventory` — 库存
- `mall_order` — 订单
- `mall_payment` — 支付
- `mall_coupon` — 优惠券
- `mall_seckill` — 秒杀
- `mall_search` — 搜索索引映射

数据库连接信息：
- Host: localhost:3306
- User: root
- Password: 123456

## 中间件地址

| 中间件 | 地址 | 账号/密码 |
|--------|------|-----------|
| Nacos | http://localhost:8848/nacos | nacos/nacos |
| Sentinel | http://localhost:8088 | sentinel/sentinel |
| RabbitMQ | http://localhost:15672 | guest/guest |
| Elasticsearch | http://localhost:9200 | — |
| Redis | localhost:6379 | 123456 |
| MySQL | localhost:3306 | root/123456 |

## 前端路由

| 路径 | 页面 | 权限 |
|------|------|------|
| / | 首页 | 公开 |
| /product/list | 商品列表 | 公开 |
| /product/:id | 商品详情 | 公开 |
| /seckill | 秒杀活动 | 公开 |
| /login | 登录 | 公开 |
| /register | 注册 | 公开 |
| /cart | 购物车 | 登录 |
| /order/checkout | 订单结算 | 登录 |
| /order/list | 我的订单 | 登录 |
| /order/:id | 订单详情 | 登录 |
| /user/profile | 个人中心 | 登录 |
| /user/address | 收货地址 | 登录 |
| /user/coupon | 我的优惠券 | 登录 |
| /admin | 管理后台 | 管理员 |
