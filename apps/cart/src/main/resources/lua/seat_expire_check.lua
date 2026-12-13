-- seat_expire_check.lua: 定时任务批量扫描已过期的 SCREENING_SEAT_LOCK
-- 由 Cron 每 1min 调用, 释放过期 30min 的临时座位锁并归还座位到场次
--
-- KEYS[1] = SCREENING_SEAT_LOCK 前缀扫描
-- KEYS[2] = 对应 SCREENING_SEAT 的映射表 (可选, 留空则不使用)
-- ARGV[1] = 过期阈值 (秒), 默认 1800
-- ARGV[2] = 本次最多处理的锁数量, 默认 1000
--
-- 返回: 本次释放的锁数量 (整数)

local expired = tonumber(ARGV[1] or 1800)
local limit = tonumber(ARGV[2] or 1000)

-- 用 SCAN 遍历锁前缀, 逐个检查 TTL
local cursor = '0'
local released = 0

repeat
    local scanResult = redis.call('SCAN', cursor, 'MATCH', 'SCREENING_SEAT_LOCK:*', 'COUNT', '500')
    cursor = scanResult[1]
    local keys = scanResult[2]

    for i = 1, #keys do
        if released >= limit then break end
        local ttl = redis.call('TTL', keys[i])
        -- TTL 返回负值表示无过期; 正值为剩余秒; 过期的锁 TTL 是 -2
        -- 我们主动检查: TTL < 0 也一并释放 (残留锁)
        if ttl < 0 or ttl > expired * 2 then
            redis.call('DEL', keys[i])
            released = released + 1
        end
    end
until cursor == '0' or released >= limit

return released
