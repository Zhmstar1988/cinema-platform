# 压测 (Gatling)

## 1. 场景设计

| 场景 | 并发 | 速率 | 时长 | 指标 |
|------|------|------|------|------|
| 电影列表浏览 | 500 | 1000/s | 5min | P99 < 10ms |
| 电影搜索热词 | 200 | 300/s | 5min | P99 < 50ms |
| 场次查询 | 300 | 500/s | 10min | P99 < 50ms |
| 选座 (Redis) | 200 | 300/s | 10min | P99 < 100ms |
| 出票 (Seata) | 100 | 50/s | 15min | P99 < 500ms |
| 支付 (三方) | 50 | 20/s | 15min | P99 < 2s |

## 2. Gatling 场景

```scala
val movieBrowse = scenario("电影列表浏览")
  .exec(http("GET /api/movie/list")
    .get("/api/movie/list?page=${randomInt}&size=20")
    .check(status.is(200)))
  .pause(500.milliseconds)
```
