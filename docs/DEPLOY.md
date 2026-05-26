# My-Mall 部署文档

## 环境要求

| 组件 | 版本 | 说明 |
|------|------|------|
| JDK | 17+ | 后端编译运行 |
| Maven | 3.8+ | 项目构建 |
| Node.js | 18+ | 前端构建 |
| Docker | 24+ | 中间件容器化 |
| Docker Compose | 2.20+ | 编排中间件 |

## 中间件部署

```bash
cd docker
docker-compose -f docker-compose.yml up -d
```

启动后验证：

```bash
# MySQL
docker exec mysql mysql -uroot -p123456 -e "SHOW DATABASES"

# Redis
docker exec redis redis-cli -a 123456 PING

# Elasticsearch
curl http://localhost:9200

# RabbitMQ 管理界面
open http://localhost:15672  # guest/guest

# Nacos 控制台
open http://localhost:8848/nacos  # nacos/nacos

# Sentinel 控制台
open http://localhost:8088  # sentinel/sentinel
```

## 数据库初始化

每个微服务启动时自动执行 Flyway 迁移，DDL 脚本位于各模块 `src/main/resources/db/migration/`。

手动初始化（可选）：
```bash
docker exec -i mysql mysql -uroot -p123456 < docker/mysql/init/init.sql
```

## 后端构建与启动

```bash
# 1. 编译所有模块
mvn clean install -DskipTests

# 2. 按顺序启动（每个模块打开新终端）
mvn spring-boot:run -pl mall-gateway
mvn spring-boot:run -pl mall-auth
mvn spring-boot:run -pl mall-user
mvn spring-boot:run -pl mall-product
mvn spring-boot:run -pl mall-inventory
mvn spring-boot:run -pl mall-order
mvn spring-boot:run -pl mall-payment
mvn spring-boot:run -pl mall-coupon
mvn spring-boot:run -pl mall-seckill
mvn spring-boot:run -pl mall-search
```

### 启动顺序建议

1. mall-gateway（网关）
2. mall-auth（认证）
3. mall-user, mall-product, mall-inventory（基础服务）
4. mall-order, mall-payment, mall-coupon（业务服务）
5. mall-seckill, mall-search（特殊服务）

## 前端构建与启动

```bash
cd mall-ui
npm install
npm run dev        # 开发模式，端口 5173
npm run build      # 生产构建，输出到 dist/
```

## 生产部署

### 后端 Jar 部署

```bash
# 构建可执行 Jar
mvn clean package -DskipTests

# 启动（以 mall-gateway 为例）
nohup java -jar mall-gateway/target/mall-gateway-1.0.0.jar \
  --spring.cloud.nacos.server-addr=localhost:8848 \
  > gateway.log 2>&1 &
```

### 前端 Nginx 部署

```nginx
server {
    listen 80;
    server_name mall.example.com;

    location / {
        root /usr/share/nginx/html;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://localhost:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### Docker Compose 全量部署（生产）

```yaml
# 生产 compose 文件待补充：包含所有微服务的 Docker 镜像
```

## 环境变量

| 变量 | 默认值 | 说明 |
|------|--------|------|
| NACOS_ADDR | localhost:8848 | Nacos 注册中心地址 |
| MYSQL_HOST | localhost | MySQL 地址 |
| MYSQL_PORT | 3306 | MySQL 端口 |
| REDIS_HOST | localhost | Redis 地址 |
| REDIS_PORT | 6379 | Redis 端口 |
| RABBITMQ_HOST | localhost | RabbitMQ 地址 |
| ES_HOST | localhost | Elasticsearch 地址 |
