# 07 - 消息驱动

## 1. RocketMQ 5.2.0 集群

- **模式**: 2 NameServer + broker-a (主) + broker-b (从) + proxy (HTTP/gRPC) + Dashboard
- **存储**: CommitLog + ConsumeQueue + IndexFile
- **Topic 数量**: 38 个核心 Topic (见下表)
- **DLQ**: 每个 Topic 自动创建 `${topic}%DLQ%${consumer_group}`

## 2. 38 Topic 清单

### Movie 领域
| Topic | 用途 | Producer | Consumer | 延时 |
|-------|------|----------|----------|------|
| MOVIE_CREATED | 电影创建 | movie-service | search-service(ES), notification-service | - |
| MOVIE_UPDATED | 电影更新 | movie-service | search-service(ES), user-service(收藏数) | - |
| MOVIE_OFF_SHELF | 电影下架 | movie-service | screening-service(取消排片) | - |
| MOVIE_RATED | 电影评分 | movie-service | search-service(ES CDC) | - |

### Screening 领域
| Topic | 用途 | Producer | Consumer | 延时 |
|-------|------|----------|----------|------|
| SCREENING_PUBLISHED | 场次发布 | screening-service | order-service, notification-service | - |
| SCREENING_STARTED | 场次开始 | Cron 触发 | ticket-service(自动释放未售) | - |
| SCREENING_FINISHED | 场次结束 | Cron 触发 | movie-service(更新销售统计) | - |
| SCREENING_CANCELLED | 场次取消 | screening-service | order-service(自动退款) | - |

### Order 领域
| Topic | 用途 | Producer | Consumer | 延时 |
|-------|------|----------|----------|------|
| ORDER_CREATED | 订单创建 | order-service | notification-service(出票提醒) | - |
| ORDER_PAID | 订单支付 | payment-service | order-service, ticket-service | - |
| ORDER_TICKETED | 订单出票 | ticket-service | notification-service(SMS/Email) | - |
| ORDER_REFUNDED | 订单退款 | payment-service | ticket-service(退票) | - |
| ORDER_EXPIRED | 订单过期 | order-service | ticket-service(释放座位) | - |
| ORDER_TIMEOUT | 订单超时 | RocketMQ delay 16级(30min) | order-service(自动关闭) | **16级=30min** |

### Payment 领域
| Topic | 用途 | Producer | Consumer | 延时 |
|-------|------|----------|----------|------|
| PAYMENT_SUCCESS | 支付成功 | payment-service | order-service | - |
| PAYMENT_FAILED | 支付失败 | payment-service | order-service | - |
| PAYMENT_REFUND | 退款发起 | payment-service | ticket-service | - |

### Ticket 领域
| Topic | 用途 | Producer | Consumer | 延时 |
|-------|------|----------|----------|------|
| TICKET_ISSUED | 出票 | ticket-service | notification-service | - |
| TICKET_REVOKED | 退票 | ticket-service | screening-service(恢复座位) | - |
| TICKET_QR_VERIFY | 扫码验票 | ops-service | - | - |

### Seat / Notification
| Topic | 用途 | Producer | Consumer |
|-------|------|----------|----------|
| SEAT_RESERVED | 座位锁定 | ticket-service | ops-service(审计) |
| SEAT_RELEASED | 座位释放 | RocketMQ delay / Cron | screening-service |
| NOTIFICATION_SEND | 发送通知 | 多个 | notification-service |

## 3. 延迟消息等级 (RocketMQ 5.2.0)

```
Level 1: 1s
Level 2: 5s
Level 3: 10s
Level 4: 30s
Level 5: 1m
Level 6: 2m
Level 7: 3m
Level 8: 4m
Level 9: 5m
Level 10: 6m
Level 11: 7m
Level 12: 8m
Level 13: 9m
Level 14: 10m
Level 15: 20m
Level 16: 30m        ← 订单超时释放座位 用这个
Level 17: 1h         ← 场次开始提醒
Level 18: 2h
```

## 4. DLQ 死信队列处理

```java
@RocketMQMessageListener(topic = "MOVIE_CREATED%DLQ%movie_consumer_group", ...)
public class MovieDlqConsumer {
    @Override
    public void onMessage(MessageExt msg) {
        // 告警: 企业微信 + 钉钉
        // 手动处理入口: ops-service 提供 retry DLQ API
        // 写入 cinema_ops 审计日志
    }
}
```
