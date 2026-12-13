-- seat_release.lua: Release seats + clear lock
-- KEYS[1] = SCREENING_SEAT:{screeningId}; KEYS[2] = SCREENING_SEAT_LOCK:{orderId}
-- ARGV[1..N] = seatCodes
if #ARGV > 0 then redis.call('SADD', KEYS[1], unpack(ARGV)) end
redis.call('DEL', KEYS[2])
return 1
