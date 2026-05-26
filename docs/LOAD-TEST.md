# My-Mall 性能测试方案

## 测试目标

验证系统在高并发场景下的稳定性，确认限流、防超卖、分布式事务等机制正常工作。

## 测试工具

推荐 JMeter 或 wrk2。

## 测试场景

### 1. 商品浏览（读场景）

**目标 QPS**: 5000
**接口**: `GET /api/product/spu/page`
**预期**: 平均响应 < 50ms（Caffeine + Redis 缓存命中）

```bash
wrk -t8 -c200 -d60s --latency "http://localhost:8080/api/product/spu/page?pageNum=1&pageSize=10"
```

### 2. 商品搜索

**目标 QPS**: 2000
**接口**: `GET /api/search/product?keyword=手机`
**预期**: 平均响应 < 100ms

```bash
wrk -t8 -c100 -d60s --latency "http://localhost:8080/api/search/product?keyword=手机"
```

### 3. 登录认证

**目标 QPS**: 1000
**接口**: `POST /api/auth/login`
**预期**: 平均响应 < 200ms

```bash
# JMeter: 100线程 x 10循环
# Body: {"username":"zhangsan","password":"123456"}
```

### 4. 秒杀场景（核心）

**目标**: 10000 并发抢 100 件商品
**接口**: `POST /api/seckill/execute`
**预期**: 
- 0 超卖（精确售出 100 件）
- < 100 个成功响应
- > 9900 个快速失败（库存不足）
- 平均响应 < 500ms

```bash
# JMeter 配置
# 线程数: 500, Ramp-Up: 5s, 循环: 20
# 使用 Synchronizing Timer (集合点) 模拟瞬时并发
```

### 5. 下单场景

**目标 QPS**: 500
**接口**: `POST /api/order/create`
**预期**:
- 分布式事务正常回滚
- 库存锁定-扣减逻辑一致
- 平均响应 < 500ms

### 6. Sentinel 限流验证

**接口**: `GET /api/product/spu/page`
**规则**: QPS 超过阈值的请求返回 429
**验证**: 使用 wrk 持续加压，观察部分请求返回 429 状态码

```bash
wrk -t16 -c500 -d30s "http://localhost:8080/api/product/spu/page?pageNum=1"
```

## JMeter 测试计划示例

秒杀场景 JMeter 脚本结构：
```
Test Plan
├── Thread Group (500 threads, 5s ramp-up, 20 loops)
│   ├── HTTP Header Manager (Authorization: Bearer ${token})
│   ├── Synchronizing Timer (500 users)
│   ├── HTTP Request (POST /api/seckill/execute)
│   └── View Results Tree
└── Aggregate Report
```

## 性能基线

| 指标 | 目标值 | 备注 |
|------|--------|------|
| 商品查询 P99 | < 50ms | 缓存命中 |
| 搜索 P99 | < 100ms | ES 查询 |
| 秒杀 P99 | < 500ms | Redis Lua 原子操作 |
| 下单 P99 | < 500ms | 分布式事务 |
| 网关转发延迟 | < 5ms | — |
| 错误率 | < 0.1% | 排除限流拒绝 |

## 关键优化建议

1. **缓存预热**: 启动时加载热数据到 Redis
2. **连接池调优**: 根据并发量调整 HikariCP maximumPoolSize
3. **JVM 调优**: `-Xms2g -Xmx2g -XX:+UseG1GC`
4. **Nginx 层**: 静态资源 CDN + 动态请求负载均衡
5. **数据库**: 读写分离 + 分库分表（后期）
