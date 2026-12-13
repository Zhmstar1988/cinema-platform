# 01 - 系统架构总览

## 1. 原始单体 vs 分布式平台

| 维度 | 原始单体 (Spring Boot 2.2.2) | 分布式微服务平台 (Spring Boot 3.2.5) |
|------|-----|------|
| 架构风格 | Monolith | 12 Microservices + API Gateway |
| 技术栈 | Spring MVC + MyBatis + Shiro | Spring Cloud Alibaba + Nacos + Sentinel + Seata + ShardingSphere + RocketMQ |
| 数据层 | MySQL 单库单表 | 12 业务库 + ShardingSphere 分片 + ES + ClickHouse + Redis Cluster |
| 高可用 | 单机 | K8s HPA + Istio MTLS + PodDisruptionBudget + AZ 多活 |
| 分布式事务 | 无 | Seata AT (全局事务超时 120s + undo_log) |
| 缓存 | 无 | Redis Cluster 6 节点 + Redisson 分布式锁 + Lua 原子脚本 |
| 搜索 | 无 | Elasticsearch 8.13 + IK + completion suggest + 聚合高亮 |
| 消息 | 无 | RocketMQ 5.2.0 38 Topic + DLQ + 延迟消息 (16级) |
| 可观测性 | 无 | Prometheus + Grafana + Loki + SkyWalking + OpenTelemetry |
| CI/CD | 无 | Jenkins + GitHub Actions + Helm + ArgoCD GitOps |
| 部署 | 本地 jar | Docker Compose (60服务) + K8s + Istio 服务网格 |

## 2. 技术栈总览

```
核心框架:
  Spring Boot 3.2.5 + Spring Cloud 2023.0.1 + Spring Cloud Alibaba 2023.0.1.0

数据存储:
  MySQL 8.0.33 + ShardingSphere 5.5.1 (4库4表 / 2库4表 / 4库16表)
  Redis 7 Cluster (6节点) + Redisson 3.27.2
  Elasticsearch 8.13 + 中文 IK Analyzer + completion suggest
  ClickHouse 23.8 (日聚合)
  Nacos 2.3.2 (注册 + 配置中心)

分布式:
  Seata 2.0.0 (AT 模式全局事务)
  RocketMQ 5.2.0 (消息驱动 + Outbox CDC + DLQ)
  Sentinel 1.8.6 (流量 + 熔断 + 降级)
  Nimbus JOSE-JWT 9.37.3 (RS256 + OAuth2 + RBAC)

K8s / 可观测:
  Kubernetes 1.28+ + Helm v3 + Kustomize + ArgoCD GitOps
  Istio 1.20 (服务网格 + MTLS + 灰度 + 流量治理)
  Prometheus + Grafana + Loki + SkyWalking + OpenTelemetry 1.35.0

前端:
  Vue 3.4 + TypeScript 5.4 + Vite 5 + Element Plus + Pinia + SSE
  Vue 3 + Vite + Ant Design Vue + ProTable
```

## 3. 12 个微服务一览

| 服务 | 端口 | 核心职责 | 存储 |
|------|------|---------|------|
| **gateway** | 8080 | API Gateway + JWT RS256 + Sentinel + 灰度 | Nacos |
| **auth** | 8081 | OAuth2 双Token + 风控 5次锁30min + RBAC | cinema_auth |
| **user** | 8082 | 用户注册/会员/积分/收藏 | cinema_user |
| **cinema** | 8083 | 影院/影厅/座位 (ShardingSphere 2库4表) | cinema_cinema |
| **movie** | 8084 | 电影/演员/导演/分类/评分 (CQRS + Outbox + ES IK) | cinema_movie + ES |
| **screening** | 8085 | 排片/场次 (Seata AT + Redis Lua 原子锁) | cinema_screening |
| **order** | 8086 | 购票订单 (Seata AT 主协调者 + 状态机) | cinema_order (4库16表) |
| **payment** | 8087 | RSA2 Alipay/Wechat + Seata AT + 退票退款 | cinema_payment |
| **ticket** | 8088 | 选座/出票 (Seata AT: 订单+库存+出票+退款) | cinema_ticket |
| **search** | 8089 | ES8 + IK completion suggest + Redis ZSet 热词 | ES + Redis |
| **notification** | 8090 | SMS/Email/WebSocket/企业微信 + MQ 异步 + DLQ | cinema_notification |
| **ops** | 8091 | 健康探针 + Sentinel 规则热编辑 + 紧急停服 + 灰度 | cinema_ops |

## 4. 系统交互图

```
                ┌──────────────┐
                │  Web 前端     │
                │ (Vue3 Web-C) │
                └──────┬───────┘
                       │ HTTPS:443
                ┌──────▼───────┐
                │  Nginx / SLB │
                └──────┬───────┘
                       │
                ┌──────▼───────┐
                │  Istio Gateway│  ← MTLS + 灰度
                └──────┬───────┘
                       │
                ┌──────▼───────┐
                │  Gateway     │  ← JWT RS256 验签 + Sentinel 限流 + WAF
                └──────┬───────┘
                       │ 内部 HTTP + Feign
        ┌──────────────┼──────────────┐
    ┌───▼──┐  ┌───────▼────┐  ┌─────▼──────┐  ...  (12 services)
    │ auth │  │   user     │  │   cinema   │
    └───┬──┘  └──────┬─────┘  └─────┬──────┘
        │            │              │
        └────────────┼──────────────┘
                     │
        ┌────────────┼────────────┐
    ┌──▼──┐   ┌──────▼─────┐  ┌──▼──┐
    │ Nacos │ │  MySQL     │  │ Redis│
    │ 注册  │ │ 12 业务库  │  │ Cluster│
    │ 配置  │ │ +Seata     │  │ +Lua │
    └──────┘ └──────┬─────┘  └──┬──┘
                    │            │
               ┌────▼──┐    ┌───▼────┐
               │Seata  │    │RocketMQ│ 38 Topic
               │AT 中心│    │ 5.2.0  │
               └───────┘    └───┬────┘
                                │
                          ┌─────▼────┐
                          │   ES 8    │ + IK + ClickHouse
                          └───────────┘
```
