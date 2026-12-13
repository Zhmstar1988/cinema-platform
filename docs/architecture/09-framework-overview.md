# 09 - 框架总览

## 1. 项目结构

```
cinema-platform/
├── pom.xml                              # 根 POM
├── .gitignore                           # 忽略 legacy/target/node_modules
│
├── platform/                            # 平台基础库
│   ├── common-core/                     # Result/ErrorCode/常量/Snowflake/分布式锁注解
│   └── common-starter/                  # 自动配置 Starter
│
├── apps/                                # 12 个微服务
│   ├── gateway/     (8080)
│   ├── auth/        (8081)
│   ├── user/        (8082)
│   ├── cinema/      (8083)
│   ├── movie/       (8084)
│   ├── screening/    (8085)
│   ├── order/       (8086)
│   ├── payment/     (8087)
│   ├── ticket/      (8088)
│   ├── search/      (8089)
│   ├── notification/(8090)
│   └── ops/         (8091)
│
├── infra/                               # 基础设施
│   ├── docker/docker-compose.yml        # 60 服务
│   ├── docker/.env.example
│   ├── nacos/shared-configs/*.yml       # 8 个共享配置
│   ├── prometheus/                      # prometheus.yml + alerts + alertmanager
│   ├── redis-cluster/redis.conf
│   └── grafana/provisioning/
│
├── deploy/                              # K8s 部署
│   ├── helm/cinema-platform/            # Chart (3 values + 7 templates)
│   ├── k8s/{base,overlays/{dev,staging,prod}}
│   ├── istio/                           # operator + traffic + networking + security
│   └── argocd/cinema-platform.yaml
│
├── ci/                                  # CI/CD
│   ├── Jenkinsfile                      # Declarative
│   └── .github/workflows/{ci,cd,security,loadtest}.yml
│
├── db/                                  # 数据库
│   ├── schema-init.sql                  # 12 业务库 + 核心表
│   └── change/V1__seata_undo_log.sql
│
├── scripts/                             # Shell 脚本
│   ├── deploy-local.sh
│   ├── k8s-apply.sh
│   ├── smoke.sh
│   └── helm-install.sh
│
├── docs/                                # 文档 (23 篇)
│   ├── architecture/01-overview.md ... 12-high-availability.md
│   ├── deployment/deployment.md
│   ├── testing/9 files
│   └── api/openapi.yaml
│
├── frontends/
│   ├── web-c/                           # Vue3 用户端
│   └── console/                         # Vue3 管理端
│
└── legacy/                              # 原始单体备份 (springbootm3kwm-original)
```

## 2. 技术选型分类 (15 类)

| 类别 | 选型 | 版本 |
|------|------|------|
| 语言 | Java | 17 |
| 核心框架 | Spring Boot | 3.2.5 |
| 微服务 | Spring Cloud | 2023.0.1 |
| 服务治理 | Spring Cloud Alibaba | 2023.0.1.0 |
| API Gateway | Spring Cloud Gateway | - |
| ORM | MyBatis-Plus | 3.5.5 |
| 分库分表 | ShardingSphere | 5.5.1 |
| 数据库 | MySQL | 8.0.33 |
| 分布式事务 | Seata | 2.0.0 |
| 消息队列 | RocketMQ | 5.2.0 |
| 服务注册/配置 | Nacos | 2.3.2 |
| 限流熔断 | Sentinel | 1.8.6 |
| 缓存 | Redis + Redisson | 7 / 3.27.2 |
| 搜索 | Elasticsearch + IK | 8.13 / V6.8.0 |
| 可观测 | OTel + Prometheus + Grafana + SkyWalking | 1.35.0 |
