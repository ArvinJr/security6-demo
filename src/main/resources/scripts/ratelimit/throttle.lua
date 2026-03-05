-- 滑动窗口限流算法
-- KEYS[1]: Redis key
-- ARGV[1]: 时间窗口（秒）
-- ARGV[2]: 最大请求数
-- ARGV[3]: 当前时间戳

local key = KEYS[1]
local timeWindow = tonumber(ARGV[1])
local maxRequests = tonumber(ARGV[2])
local currentTimestamp = tonumber(ARGV[3])

-- 移除时间窗口外的记录
redis.call('ZREMRANGEBYSCORE', key, '-inf', currentTimestamp - timeWindow)

-- 获取当前请求数
local count = redis.call('ZCARD', key)

if count < maxRequests then
	-- 添加当前请求
	redis.call('ZADD', key, currentTimestamp, currentTimestamp .. ':' .. math.random())
	redis.call('EXPIRE', key, timeWindow + 1)
	return {1, maxRequests - count, 0}
else
	-- 计算剩余等待时间
	local oldest = redis.call('ZRANGE', key, 0, 0, 'WITHSCORES')
	if #oldest > 0 then
		local oldestScore = tonumber(oldest[2])
		local remainingTime = oldestScore + timeWindow - currentTimestamp
		return {0, 0, remainingTime > 0 and remainingTime or 0}
	else
		return {0, 0, timeWindow}
	end
end