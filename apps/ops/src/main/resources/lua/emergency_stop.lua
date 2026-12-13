-- emergency_stop.lua: 紧急停服脚本
-- 执行 Sentinel 降级标记 + Redis flag + 清除高频热点缓存, 把整个平台切到 DEGRADED 状态
--
-- KEYS[1] = OPS_EMERGENCY_STOP      (String: 全局紧急停服标志)
-- KEYS[2] = OPS_DEGRADE_RULES       (Hash: 各服务降级规则快照)
-- ARGV[1] = stopReason              停服原因 (写入 flag 作为 value)
-- ARGV[2] = operator                操作人
--
-- 返回: 1 成功

local flagKey = KEYS[1]
local rulesKey = KEYS[2]
local reason = ARGV[1] or 'unknown'
local operator = ARGV[2] or 'system'

-- 1) 设置全局紧急停服标志 (无过期, 需手动恢复)
redis.call('SET', flagKey, reason .. '|operator=' .. operator .. '|ts=' .. redis.call('TIME')[1])

-- 2) 给每个已知服务写 DEGRADED 规则 (供 Sentinel 动态读取)
local services = {'order', 'ticket', 'payment', 'screening', 'movie', 'search', 'notification', 'user'}
for i = 1, #services do
    redis.call('HSET', rulesKey, services[i], 'DEGRADED')
end
redis.call('EXPIRE', rulesKey, 86400)

-- 3) 清掉热点缓存让降级期间不再堆积脏数据
redis.call('DEL', 'MOVIE_HOT_TOP')
redis.call('DEL', 'SEARCH_HOT_WORDS')

return 1
