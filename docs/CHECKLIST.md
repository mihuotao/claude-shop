# My-Mall 项目验收清单

## 架构与基础设施

- [x] 微服务架构（10 个模块 + 1 个前端）
- [x] Spring Cloud Alibaba 技术栈
- [x] Nacos 注册中心 & 配置中心
- [x] Docker Compose 中间件部署
- [x] 每个微服务独立数据库
- [x] Maven BOM 依赖管理 + monorepo

## 核心功能

- [x] 用户注册/登录（JWT + Redis Token）
- [x] 商品浏览（分类、搜索、分页）
- [x] 商品详情（SKU 规格选择）
- [x] 购物车（本地存储）
- [x] 订单创建（分布式事务 @GlobalTransactional）
- [x] 订单管理（列表、详情、取消、确认收货）
- [x] 30 分钟超时自动取消（RabbitMQ 延迟队列）
- [x] 收货地址管理（CRUD + 默认地址）
- [x] 优惠券（发放、领取、使用）
- [x] Elasticsearch 商品搜索
- [x] 秒杀活动（Redis Lua 原子扣减）
- [x] 管理后台（仪表盘 + CRUD 管理）

## 高并发与稳定性

- [x] 4 层防超卖体系
  - Gateway Sentinel 限流
  - Redisson 分布式锁
  - Redis Lua 原子扣减
  - MySQL 乐观锁（version）
- [x] 缓存策略（Caffeine 本地 + Redis 分布式）
- [x] 缓存穿透保护（NullMarker + 短期缓存）
- [x] 接口幂等（@Idempotent + Redis setIfAbsent）
- [x] 异步线程池（CallerRunsPolicy 拒绝策略）
- [x] 消息队列手动 ACK + 死信处理

## 安全

- [x] JWT Token 认证
- [x] Gateway 白名单路由
- [x] 密码 BCrypt 加密
- [x] CORS 跨域配置
- [x] SQL 注入防护（MyBatis-Plus BlockAttack）
- [x] 管理后台权限校验

## 前端

- [x] Vue3 + Vite + Element Plus
- [x] 用户端 14 个页面
- [x] 管理端 7 个页面
- [x] Pinia 状态管理 + 持久化
- [x] Axios 拦截器（Token 注入 + 401 处理）
- [x] 路由守卫（登录校验 + 管理员校验）
- [x] 响应式布局

## 运维与交付

- [x] Docker Compose 中间件一键部署
- [x] 数据库初始化脚本
- [x] 部署文档（DEPLOY.md）
- [x] API 文档（API.md）
- [x] 开发指南（DEVELOP.md）
- [x] 性能测试方案（LOAD-TEST.md）
- [x] 项目验收清单（本文档）

## 待完善项（建议后续迭代）

- [ ] 单元测试与集成测试覆盖
- [ ] CI/CD 流水线（GitHub Actions / Jenkins）
- [ ] Kubernetes 部署配置（Helm Chart）
- [ ] 分布式链路追踪（SkyWalking / Zipkin）
- [ ] 统一日志收集（ELK）
- [ ] 数据库读写分离
- [ ] 前端 E2E 测试
- [ ] 移动端适配（H5 / 小程序）
- [ ] 促销引擎（满减、满赠、多件折扣）
- [ ] 评价系统
- [ ] 物流追踪对接
- [ ] 发票管理
