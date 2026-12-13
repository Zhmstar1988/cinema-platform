# 06 - 缓存策略

## 1. Redis Key 全表 (17 个)

| Key | 类型 | TTL | 用途 | 更新策略 |
|-----|------|-----|------|---------|
| `MOVIE_HOT_TOP` | ZSet | 永久 | 电影热词 Top | 搜索服务每天 02:00 聚合 |
| `MOVIE_DETAIL:{id}` | Hash | 30min | 电影详情 | movie-service 写时失效 |
| `MOVIE_LIST_CACHE:{page}:{size}` | String | 5min | 电影列表 | TTL + 写后双删 |
| `SCREENING_SEAT:{screeningId}` | Set | 场次结束后7天 | 已售座位 | 选座实时更新 |
| `SCREENING_LOCK:{cinema}:{hall}:{date}` | String | 30s | 排片排他锁 | Redis Lua CAS |
| `SEAT_TEMP_LOCK:{screening}:{seat}` | String | **900s** | 用户选座锁定 | 过期自动释放 |
| `ORDER_IDEMPOTENT:{uid}:{sid}:{date}` | String | 24h | 订单幂等 | SETNX |
| `PAYMENT_IDEMPOTENT:{orderId}` | String | 24h | 支付幂等 | SETNX |
| `CAPTCHA:{uuid}` | String | 5min | 图形验证码 | TTL |
| `SMS_CODE:{phone}` | String | 5min | 短信验证码 | TTL |
| `LOGIN_FAIL:{username}` | String | 30min | 登录失败计数 | INCR + EXPIRE |
| `LOGIN_LOCKED:{username}` | String | 1800s | 账号锁定标记 | TTL 30min |
| `USER_TOKEN:{token}` | Hash | JWT 过期时间 | Token 信息 | 登录时创建 |
| `USER_INFO:{userId}` | Hash | 30min | 用户信息缓存 | Caffeine + Redis 二级缓存 |
| `HALL_SEAT_MAP:{hallId}` | Hash | 永久 | 影厅座位结构 | 影厅创建/修改时 |
| `API_RATE_LIMIT:{ip}:{api}` | String | 1s | Sentinel 替代 | INCR 滑动窗口 |
| `SEARCH_HOT_WORDS` | ZSet | 永久 | 搜索热词 | ZINCRBY |

## 2. Redis Lua 原子脚本

### `screening_lock.lua` (场次排片排他)
```lua
-- 同一影厅同一日期只允许一个排片操作
local key = KEYS[1]           -- SCREENING_LOCK:{cinema}:{hall}:{date}
local lock_val = ARGV[1]      -- lock value (uuid)
local ttl = tonumber(ARGV[2]) -- 30s

local current = redis.call('GET', key)
if current then
    return 0  -- 已上锁
end
redis.call('SET', key, lock_val, 'PX', ttl)
return 1
```

### `seat_reserve.lua` (选座原子操作)
```lua
local seat_set = KEYS[1]      -- SCREENING_SEAT:{screeningId} (已售)
local temp_lock = KEYS[2]     -- SEAT_TEMP_LOCK:{screening}:{seat} (临时锁)
local seat = ARGV[1]
local lock_val = ARGV[2]
local ttl = tonumber(ARGV[3]) -- 900s

-- 已售?
if redis.call('SISMEMBER', seat_set, seat) == 1 then
    return -1
end
-- 已有临时锁?
if redis.call('EXISTS', temp_lock) == 1 then
    return -2
end
redis.call('SET', temp_lock, lock_val, 'PX', ttl)
return 1
```

### `seat_release.lua` (释放座位)
```lua
local seat_set = KEYS[1]
local temp_lock = KEYS[2]
local seat = ARGV[1]
redis.call('SREM', seat_set, seat)
redis.call('DEL', temp_lock)
return 1
```

## 3. 缓存三大问题

| 问题 | 危害 | 解决方案 |
|------|------|---------|
| **穿透** (查不存在) | DB 被空查询打爆 | 布隆过滤器 + 空值缓存 TTL 1min |
| **击穿** (热点 key 过期) | DB 瞬时压力 | 互斥锁 double check + 热点永不过期 |
| **雪崩** (大量 key 同时过期) | DB 持续高压 | TTL 加随机偏移 + Sentinel 熔断降级 |

## 4. Caffeine + Redis 二级缓存

```
用户信息查询:
  L1: Caffeine (heap, 1000 entries, 5min)
  L2: Redis (network, Hash, 30min)
  L3: MySQL

缓存更新策略:
  写: DB update → 删除 Redis key → Caffeine invalidate
  删: DB delete → 删除 Redis key → Caffeine invalidate
  避免 Cache Aside 双删间隔导致脏读
```
