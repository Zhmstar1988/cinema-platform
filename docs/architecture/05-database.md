# 05 - 数据库与分片

## 1. MySQL 实例

| 库 | 分片策略 | 分片键 | 说明 |
|----|---------|--------|------|
| cinema_auth | 单库单表 | - | 权限模型数据量小 |
| cinema_user | 单库单表 | - | 用户数据量 |
| cinema_cinema | 2库4表 | cinemaId hash | 影院 2 库 × 4 表 |
| cinema_movie | 4库4表 | movieId hash | 电影数据增长快 |
| cinema_screening | 单库单表 | - | 场次按日期聚合查询 |
| cinema_order | 4库16表 | orderId hash | **最大量** 4库16表 |
| cinema_payment | 单库单表 | - | 支付流水 |
| cinema_ticket | 单库单表 | - | 票 |
| cinema_notification | 单库单表 | - | 通知 |
| cinema_seata | undo_log per branch | - | Seata AT undo_log |
| cinema_config | Nacos-like fallback | - | 配置 fallback |
| cinema_ops | 单库单表 | - | 审计日志/紧急停服 |

## 2. ShardingSphere 配置 (片段)

```yaml
rules:
  sharding:
    tables:
      cinema:
        actual-data-nodes: ds_cinema_$->{0..1}.cinema_$->{0..3}
        database-strategy:
          standard:
            sharding-column: cinema_id
            sharding-algorithm-name: cinema-mod
        table-strategy:
          standard:
            sharding-column: cinema_id
            sharding-algorithm-name: cinema-mod-4

      movie:
        actual-data-nodes: ds_movie_$->{0..3}.movie_$->{0..3}
        database-strategy:
          standard: { sharding-column: movie_id, sharding-algorithm-name: movie-mod }
        table-strategy:
          standard: { sharding-column: movie_id, sharding-algorithm-name: movie-mod-4 }

      orders:
        actual-data-nodes: ds_order_$->{0..3}.orders_$->{0..15}
        database-strategy:
          standard: { sharding-column: order_id, sharding-algorithm-name: order-mod }
        table-strategy:
          standard: { sharding-column: order_id, sharding-algorithm-name: order-mod-16 }
```

## 3. 主从读写分离

- `write_ds_0` / `write_ds_1`: 写
- `read_ds_0` / `read_ds_1`: 读 (异步复制延迟 ms 级)
- ShardingSphere `readwrite-splitting` rule + `auto-aware`

## 4. ClickHouse 日聚合 (宽表 MergeTree)

```sql
CREATE TABLE cinema_stats_daily
(
    stat_date Date,
    cinema_id Int64,
    movie_id Int64,
    screening_count UInt32,
    total_tickets UInt32,
    total_revenue Decimal(12,2),
    avg_price Decimal(6,2),
    occupancy_rate Decimal(5,2),
    created_at DateTime
) ENGINE = MergeTree()
PARTITION BY toYYYYMM(stat_date)
ORDER BY (stat_date, cinema_id, movie_id);
```

## 5. RPO / RTO

| 场景 | RPO | RTO | 手段 |
|------|-----|-----|------|
| MySQL 主库宕机 | 0 | < 30s | 主从切换 + Semi-Sync |
| Redis Cluster 节点故障 | 0 | < 10s | Auto Failover (1 主 2 从) |
| ES 节点故障 | 0 | < 60s | 副本分片自动恢复 |
| K8s Pod 崩溃 | 0 | < 30s | Deployment HPA + Istio |
| 整个 AZ 故障 | 分钟级 | < 10min | 3 Region + 跨 Region 流量切换 |
