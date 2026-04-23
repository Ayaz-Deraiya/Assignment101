local count = redis.call('INCR', KEYS[1])
if count > 100 then
    redis.call('DECR', KEYS[1])
    return 0
end
return 1
