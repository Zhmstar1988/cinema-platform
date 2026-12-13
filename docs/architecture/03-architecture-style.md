# 03 - 架构风格与决策

## 1. 架构决策表 (12 ADR)

| # | 决策 | 选择 | 理由 |
|---|------|------|------|
| 01 | 架构风格 | 微服务 + 服务网格 (Istio) | 单体 → 微服务支持独立扩缩容；Istio 简化流量治理 |
| 02 | 网关 | Spring Cloud Gateway + Sentinel | 统一入口、限流、熔断、灰度 |
| 03 | 注册中心 | Nacos | 同时支持服务发现 + 配置中心 |
| 04 | 配置管理 | Nacos 8 共享配置 (common/sentinel/seata/redis/mysql-sharding/jwt/gateway/rocketmq) | 动态刷新 + 多环境隔离 |
| 05 | 分布式事务 | Seata AT 120s超时 | 选座出票涉及多库；AT 模式对业务代码侵入最小 |
| 06 | 分片 | ShardingSphere movie 4库4表 / cinema 2库4表 / order 4库16表 | 按业务主键 hash，避免热点 |
| 07 | 缓存 | Redis Cluster 6节点 + Redisson | 分布式锁 + 热点缓存 + Lua 原子操作 |
| 08 | 消息驱动 | RocketMQ 5.2.0 + Outbox CDC + DLQ | 解耦 + 异步 + 最终一致性 |
| 09 | 搜索 | ES 8.13 + IK Analyzer | 中文分词 + completion suggest + 聚合高亮 |
| 10 | 鉴权 | JWT RS256 + OAuth2 + RBAC + 风控 | RSA 非对称 + 5次失败锁30min + 双Token |
| 11 | 可观测 | OTel + Prometheus + Grafana + SkyWalking + Loki | OpenTelemetry 统一埋点标准 |
| 12 | 部署 | Helm + K8s + Istio + ArgoCD GitOps | 声明式 + 多环境 + Git as Single Source of Truth |

## 2. 一致性策略 (混合一致性)

| 业务场景 | 一致性模型 | 实现 |
|----------|-----------|------|
| 场次排片锁 | 强一致 | Seata AT + Redis Lua `screening_lock.lua` |
| 选座 → 出票 | 强一致 | Seata AT 全局事务 (hold → reserve → createOrder → payment) |
| 电影评分聚合 | 最终一致 | Outbox CDC → RocketMQ → ES ratingCountStar1..5 |
| 订单超时释放 | 最终一致 | RocketMQ delay 16级(30min) + Cron 5min 双保险 |
| 电影列表搜索 | 最终一致 | RocketMQ CDC + Outbox Pattern |
| 通知发送 | 最终一致 | MQ 异步 + DLQ 兜底 |
| 用户登录风控 | 强一致 | Redis INCR + SETNX 原子操作 |

## 3. CQRS 读写分离 (Movie)

```
Write Side (movie-service):
  movie.create() / movie.update() → Outbox CDC → RocketMQ MOVIE_CREATED/UPDATED

Read Side (search-service):
  RocketMQ Consumer → ES Index (IK分词 + completion suggest)
  用户搜索 → ES Query (聚合高亮 + 热词推荐)
```
