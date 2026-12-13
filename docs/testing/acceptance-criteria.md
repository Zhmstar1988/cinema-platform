# 验收标准 (Acceptance Criteria)

## 1. 功能验收

| # | 验收项 | 标准 |
|---|--------|------|
| A01 | 用户注册/登录 | 注册后 5s 可登录; 错误密码 5 次锁定 30min |
| A02 | 电影 CRUD | Admin 创建电影 → 列表 → 详情 → 下架 |
| A03 | 影院/影厅管理 | 创建影院 + 影厅 (行数 × 列数 = 总座位) |
| A04 | 排片冲突检测 | 同一影厅同一日期时段 → Seata + Redis Lua 阻止 |
| A05 | 选座 15min 锁定 | 用户选座 → Redis TTL 900s 自动释放 |
| A06 | 出票 Seata AT | 订单→座位→支付→出票 全局事务 |
| A07 | 订单超时 30min | RocketMQ delay 16 级 自动关闭订单 |
| A08 | 支付 RSA2 | 支付宝/微信验签 + 回调幂等 |
| A09 | 电影搜索 | ES IK 中文分词 + 热词补全 + 聚合高亮 |
| A10 | 通知 | SMS/Email/WebSocket 正常 + DLQ 兜底 |

## 2. 非功能验收

| # | 验收项 | 标准 |
|---|--------|------|
| N01 | P99 电影列表 | < 10ms |
| N02 | P99 选座 | < 50ms |
| N03 | P99 出票 | < 200ms |
| N04 | 零数据丢失 | Chaos 注入后无不一致 |
| N05 | 自动扩缩 | HPA 在 3min 内响应 30% 负载变化 |
| N06 | 熔断有效 | Sentinel 规则可在 Nacos Dashboard 热编辑 |
| N07 | 可观测 | Prometheus + Grafana + SkyWalking 全链路可查 |
