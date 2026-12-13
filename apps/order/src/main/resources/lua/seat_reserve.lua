-- seat_reserve.lua: Redis Lua 原子占座
-- KEYS[1] = SCREENING_SEAT:{screeningId}   Set of available seats
-- KEYS[2] = SCREENING_SEAT_LOCK:{orderId}  String seat lock
-- ARGV[1..N] = seatCodes; ARGV[N+1] = lease seconds (default 1800)
-- Returns: count on success; -1=seat sold; -2=lock conflict
local screenKey = KEYS[1]
local lockKey = KEYS[2]
local seatCount = #ARGV - 1
local lease = tonumber(ARGV[seatCount + 1] or 1800)
for i = 1, seatCount do
    if redis.call('SISMEMBER', screenKey, ARGV[i]) == 0 then return -1 end
end
if redis.call('SETNX', lockKey, 'locked') == 0 then return -2 end
redis.call('EXPIRE', lockKey, lease)
return redis.call('SREM', screenKey, unpack(ARGV, 1, seatCount))
