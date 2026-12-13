# 02 - 微服务拆分与边界

## 1. 限界上下文 (Bounded Context) 划分

根据小徐影城业务领域，将系统划分为 12 个限界上下文:

```
                    ┌──────────────────────────────────┐
                    │        影院业务中台 (Cinema)      │
                    └──────────┬───────────────────────┘
                               │
        ┌──────────────────────┼───────────────────────────┐
        │                      │                           │
   ┌────▼────┐           ┌────▼─────┐                ┌────▼──────┐
   │ 通用域  │           │ 核心域    │                │ 支撑域     │
   │ (Auth)  │           │          │                │            │
   └─────────┘           └────┬─────┘                └────┬──────┘
                              │                           │
     ┌────────────────────────┼──────────────────┐        │
     │                        │                  │        │
  ┌──▼──┐  ┌─────┐  ┌─────┐  │  ┌──────┐  ┌─────▼────┐  │
  │movie│  │screen│ │order│  │  │ticket│  │payment   │  │
  └──┬──┘  └──┬──┘  └──┬──┘  │  └──┬───┘  └──────────┘  │
     │        │        │     │     │                    │
  ┌──▼────────▼────────▼─────▼─────▼─────────────────────▼─────┐
  │                   User / Auth 统一身份域                      │
  │         auth-service (RBAC + JWT RS256 + 风控5次锁30min)     │
  │         user-service (会员/积分/收藏/地址)                    │
  └──────────────────────────────────────────────────────────────┘
                              │
  ┌───────────────────────────▼────────────────────────────────┐
  │                   基础设施支撑                                 │
  │  notification / search / ops                                 │
  └──────────────────────────────────────────────────────────────┘
```

## 2. 统一语言 (Ubiquitous Language)

| 术语 | 英文 | 定义 |
|------|------|------|
| 影院 | Cinema | 提供放映服务的物理场所 |
| 影厅 | Hall | 影院内的放映厅 (2D/3D/IMAX/4DX/VIP) |
| 场次 | Screening | 某电影在某影厅某时段的放映安排 |
| 座位 | Seat | 影厅内的座位坐标 (A1=A行1号) |
| 选座 | Seat Reservation | 用户锁定座位 15min (Redis Set原子 + RocketMQ delay 30min释放 + Cron 5min双保险) |
| 出票 | Ticket Issuance | Seata AT 事务: 订单+库存+出票+退款 |
| 订单 | Order | 购票交易的核心状态机 (PENDING→PAID→TICKETED→REFUNDED→EXPIRED) |
| 排片冲突 | Screening Conflict | 同一影厅同一时间段的排他锁 (Redis Lua 原子锁) |

## 3. 服务间调用关系

```
gateway → auth (验签)
gateway → {user|cinema|movie|screening|...} (转发)

order → screening (hold座位)          [Feign]
order → ticket   (reserve+出票)       [Seata AT]
order → payment  (create支付单)        [Seata AT]

ticket → screening (释放座位)          [Feign + MQ]
payment → order    (支付回调更新状态)   [MQ: PAYMENT_SUCCESS]

movie → search    (CDC 同步ES)         [MQ: MOVIE_CREATED/UPDATED]
movie → user      (更新收藏计数)        [MQ]

screening → ticket (场次开始自动释放未售座位) [MQ: SCREENING_STARTED]
order → notification (出票成功推送)     [MQ: TICKET_ISSUED → NOTIFICATION_SEND]
```

## 4. 反模式避免

| 反模式 | 本平台的处理方式 |
|--------|-----------------|
| 分布式单体 (Distributed Monolith) | 每个服务独立 DB、独立部署单元；禁止跨服务 Join |
| 共享数据库 | 12 业务库严格隔离；服务间通过 Feign + RocketMQ 通信 |
| 大爆炸式拆分 | 基于原始单体的 14 张表 → 分布到 12 个限界上下文，数据归属清晰 |
