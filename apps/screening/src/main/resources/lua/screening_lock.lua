-- screening_lock.lua: Hall/date conflict distributed lock
-- KEYS[1] = SCREENING_LOCK:{cinemaId}:{hallId}:{date}
-- ARGV[1] = lockValue; ARGV[2] = lease seconds
local k = KEYS[1]
if redis.call('SETNX', k, ARGV[1]) == 1 then
    redis.call('EXPIRE', k, tonumber(ARGV[2]))
    return 1
end
return 0
