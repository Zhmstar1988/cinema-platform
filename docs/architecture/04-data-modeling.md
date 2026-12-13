# 04 - 数据建模

## 1. ER 总览

```
cinema ─┬─ hall ─┬─ seat(layout JSON)
        │        └─ screening ─┬─ order ─┬─ payment
        │                       │          └─ ticket (qr_code)
        └─ ...                  └─ ticket
                               
movie ── actor ── movie_actor (join)
     ── category
     ── rating(user_id, star1..5) ── agg by CDC → ES

user ── user_profile ── user_favorite(movie_id)
     ── user_points_log
     ── user_address

auth ── user ── user_role ── role ── role_permission ── permission
     ── refresh_token
```

## 2. CQRS + Outbox CDC

Movie 服务的 Outbox Pattern:
- 写端: 业务表 + outbox_event 表在同一事务中
- CDC: RocketMQ 订阅 outbox 变更
- 读端: search-service 消费消息更新 ES 索引

## 3. 快照 (Saga / 长事务)

订单创建过程 (Seata AT 全局事务):
```
BEGIN GLOBAL TX
  screening.holdSeats()           ← 预留座位 (Redis Set)
  ticket.reserveSeats()           ← Seata AT: 写入 reservation 表
  order.create()                  ← Seata AT: 订单状态 PENDING
  payment.createPaymentRecord()   ← Seata AT: 支付单
  screening.decrementAvailable()  ← Seata AT: 场次座位数
COMMIT
```

## 4. 多租户预留

- 当前单租户: `X-Tenant-Id` header 默认忽略
- 未来多租户: CinemaContext.tenantId + SQL 拦截器 + 租户隔离 key
