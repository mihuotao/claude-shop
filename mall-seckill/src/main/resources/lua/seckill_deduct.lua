-- 秒杀库存扣减 Lua 脚本（原子操作）
-- KEYS[1]: seckill:stock:${activityId}:${skuId}  库存 key
-- KEYS[2]: seckill:user:${activityId}:${skuId}   已购用户 set
-- ARGV[1]: userId
-- ARGV[2]: limitPerUser
-- 返回: 0=扣减成功, -1=库存不足, -2=用户已超过限购

local stock = tonumber(redis.call('get', KEYS[1]))
if stock == nil then
    return -1
end
if stock <= 0 then
    return -1
end

local userCount = redis.call('scard', KEYS[2])
if userCount >= tonumber(ARGV[2]) then
    return -2
end

redis.call('decr', KEYS[1])
redis.call('sadd', KEYS[2], ARGV[1])
return 0
