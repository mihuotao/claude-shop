# My-Mall API 文档

## 通用约定

- Base URL: `http://localhost:8080/api`
- 认证方式: Bearer Token (JWT)
- 响应格式: `{ "code": 200, "message": "success", "data": {} }`

## 状态码

| code | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未认证 |
| 403 | 无权限 |
| 404 | 数据不存在 |
| 429 | 限流 |
| 500 | 服务器错误 |

## 认证模块 /auth

### POST /auth/login
```json
// Request
{ "username": "zhangsan", "password": "123456" }
// Response
{ "code": 200, "data": { "token": "xxx", "userId": 1, "username": "zhangsan", "nickname": "张三", "roles": ["ROLE_USER"], "permissions": [] } }
```

### POST /auth/register
```json
// Request
{ "username": "newuser", "password": "123456", "phone": "13800138000" }
// Response
{ "code": 200, "message": "注册成功" }
```

### POST /auth/refresh
刷新 Token，Header: `Authorization: Bearer <token>`

### POST /auth/logout
登出，清除 Redis 中的 Token

## 商品模块 /product

### GET /product/category/tree
获取分类树

### POST /product/spu/page
```json
// Request
{ "pageNum": 1, "pageSize": 10, "keyword": "手机", "orderBy": "sales", "categoryId": 1 }
```

### GET /product/spu/{id}
获取 SPU 详情

### GET /product/sku/spu/{spuId}
获取 SPU 下的 SKU 列表

### GET /product/sku/code/{code}
按 SKU 编码查询

### GET /product/brand/list
品牌列表

## 订单模块 /order

### POST /order/create
```json
// Request
{ "items": [{ "skuId": 1, "quantity": 2 }], "addressId": 1, "couponId": null, "totalAmount": 199.00 }
```

### GET /order/{id}
订单详情

### GET /order/page?pageNum=1&pageSize=10&status=1
订单分页查询

### POST /order/{id}/cancel?reason=xxx
取消订单

### POST /order/{id}/confirm-receive
确认收货

## 支付模块 /payment

### POST /payment/create?orderNo=xxx&payType=1
创建支付

### GET /payment/order/{orderNo}
查询支付状态

## 优惠券 /coupon

### GET /coupon/template/{id}
优惠券模板详情

### POST /coupon/receive/{templateId}
领取优惠券

### GET /coupon/list?status=0
用户优惠券列表（0-未使用, 1-已使用, 2-已过期）

## 秒杀 /seckill

### POST /seckill/execute?activityId=1&skuId=1
执行秒杀

## 搜索 /search

### GET /search/product?keyword=手机&pageNum=1&pageSize=10
商品搜索

## 用户模块 /user

### GET /user/member/{id}
用户信息

### GET /user/address/list
地址列表

### GET /user/address/default
默认地址

### POST /user/address
新增地址
```json
{ "contactName": "张三", "contactPhone": "13800138000", "province": "广东省", "city": "深圳市", "district": "南山区", "detail": "科技园路1号", "isDefault": true }
```

### PUT /user/address/{id}
更新地址

### DELETE /user/address/{id}
删除地址

### PUT /user/address/{id}/default
设为默认地址

## 管理后台 /admin

### GET /admin/dashboard
仪表盘数据

### GET /admin/product/page
商品管理列表

### PUT /admin/product/{id}
更新商品

### GET /admin/order/page
订单管理列表

### PUT /admin/order/{id}/status?status=3
更新订单状态

### GET /admin/user/page
用户管理列表

### PUT /admin/user/{id}/status?status=1
更新用户状态

### GET /admin/inventory/stock/page
库存管理列表

### PUT /admin/inventory/stock/{id}
调整库存

### GET /admin/coupon/template/page
优惠券模板列表

### POST /admin/coupon/template
创建优惠券模板

### GET /admin/seckill/activity/page
秒杀活动列表

### POST /admin/seckill/activity
创建秒杀活动

### PUT /admin/seckill/activity/{id}
更新秒杀活动
