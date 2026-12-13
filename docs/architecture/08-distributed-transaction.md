# 08 - 分布式事务

## 1. Seata AT 模式全景

```
Seata Server (TC):
  Port: 8091 / 7091 (gRPC)
  Store: MySQL (cinema_seata)
  Config + Registry: Nacos

AT 模式组件:
  Global Transaction Coordinator (TC): 协调者
  Transaction Manager (TM): 全局事务管理器
  Resource Manager (RM): 资源管理器 (每个微服务的数据源代理)

全局事务超时: 120s
undo_log per 业务库
```

## 2. 订单创建 Seata AT 全流程

```
order-service (TM, Global Transaction Coordinator)
│
├── screening-service (RM)
│   └── UPDATE screening SET sold_seats = sold_seats + ?
│       Seata: 捕获 before/after image → 写入 undo_log_screening
│
├── ticket-service (RM)
│   └── INSERT ticket_reservation (...)
│       Seata: 捕获 before/after image → 写入 undo_log_ticket
│
├── order-service (RM, 自身)
│   └── INSERT orders (...)
│       Seata: 捕获 before/after image → 写入 undo_log_order
│
├── payment-service (RM)
│   └── INSERT payment_record (...)
│       Seata: 捕获 before/after image → 写入 undo_log_payment
│
└── TC
    └── 所有 RM 成功 → 异步提交 (undo_log 最终清理)
    └── 任一失败 → 回滚 undo_log → 全局回滚
```

## 3. 四种分布式事务决策矩阵

| 方案 | 一致性 | 性能 | 实现复杂度 | 适用场景 | 本平台用法 |
|------|--------|------|-----------|---------|-----------|
| **Seata AT** | 强 | 高 | 低 (数据源代理) | 短链路跨库事务 | 订单→出票→支付 |
| **Seata TCC** | 强 | 高 | 高 (三阶段) | 长事务+高并发 | 预留 (积分/会员) |
| **RocketMQ 事务消息** | 最终 | 高 | 中 | 异步解耦 | 支付回调→订单更新 |
| **Outbox + CDC** | 最终 | 高 | 低 | 事件驱动 | Movie CDC → ES |

## 4. 四大问题处理

| 问题 | 场景 | 解决方式 |
|------|------|---------|
| **写悬挂** (Read Before Write) | 订单超时 → 关闭 → 用户支付 → 订单被回滚 | 业务状态机 + 幂等 check (order.status == PENDING) |
| **空回滚** (回滚时业务记录不存在) | 网络分区导致 RM 未收到分支注册 | Seata AT 自动处理: 无 undo_log 则空回滚 |
| **重复提交 / 重复回滚** | 网络超时重试 | Seata AT 幂等表 (global_table) + 业务幂等 SETNX |
| **脏写** (全局回滚覆盖本地提交) | 本地事务先提交 → 全局回滚 | Seata 1.5+ 的全局锁 + undo_log before image 回滚时 compare-and-set |

## 5. Saga 长事务 (场次创建 7 步)

```
START SAGA screening.create
  → Step 1: cinema.validateHallSeats()          compensate: hall.unreserve
  → Step 2: screening.insertDraft()
  → Step 3: screening.calculateConflict()        ← Redis Lua 原子锁
  → Step 4: screening.updatePublished()
  → Step 5: ticketService.prepareSeatReservations() compensate: rollback
  → Step 6: redis.setTempLocks(seatIds)         ← 15min TTL
  → Step 7: mq.send SCREENING_PUBLISHED

  任一步失败 → Compensate 按逆序执行
```
