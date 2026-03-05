package com.arvinxy.utils;

import com.arvinxy.properties.RateLimitProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 限流工具类
 *
 * @author arvin
 * @date 2026/02/13
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitUtils {

	private final RedisTemplate<String, Object> redisTemplate;
	private final RateLimitProperties properties;

	/**
	 * 防抖检查
	 * @param key 唯一标识
	 * @return 是否通过检查
	 */
	public boolean checkDebounce(String key) {
		Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "1", properties.getDebounce().getTimeoutMs(), TimeUnit.MILLISECONDS);
		return Boolean.TRUE.equals(success);
	}

	/**
	 * 节流检查（滑动窗口）
	 * @param key 唯一标识
	 * @return 限流结果
	 */
	public RateLimitResult checkThrottle(String key) {
		DefaultRedisScript<List> script = new DefaultRedisScript<>();
		script.setScriptText(getThrottleScript());
		script.setResultType(List.class);

		List<Long> result = redisTemplate.execute(
				script,
				Collections.singletonList(key),
				properties.getThrottle().getTimeWindowSeconds().toString(),
				properties.getThrottle().getMaxRequests().toString(),
				String.valueOf(System.currentTimeMillis() / 1000)
		);

		if (result != null && result.size() >= 3) {
			Long allowed = result.get(0);
			Long remainingCount = result.get(1);
			Long remainingTime = result.get(2);
			return new RateLimitResult(allowed == 1, remainingTime, remainingCount);
		}

		// 默认允许
		return new RateLimitResult(true, 0L, properties.getThrottle().getMaxRequests());
	}

	/**
	 * 检查账户是否被锁定
	 * @param account 账户标识
	 * @return 限流结果
	 */
	public RateLimitResult checkAccountLocked(String account) {
		String lockKey = properties.getFailLimit().getAccount().getKeyPrefix() + ":lock:" + account;
		Long ttl = redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
		if (ttl != null && ttl > 0) {
			return new RateLimitResult(false, ttl, 0L);
		}
		return new RateLimitResult(true, 0L, 0L);
	}

	/**
	 * 检查 IP 是否被锁定
	 * @param ip IP地址
	 * @return 限流结果
	 */
	public RateLimitResult checkIpLocked(String ip) {
		String lockKey = properties.getFailLimit().getIp().getKeyPrefix() + ":lock:" + ip;
		Long ttl = redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
		if (ttl != null && ttl > 0) {
			return new RateLimitResult(false, ttl, 0L);
		}
		return new RateLimitResult(true, 0L, 0L);
	}

	/**
	 * 记录登录失败
	 * @param account 账户标识
	 * @param ip IP地址
	 */
	public void recordLoginFailure(String account, String ip) {
		// 记录账户失败次数
		if (account != null && !account.isEmpty()) {
			String accountFailKey = properties.getFailLimit().getAccount().getKeyPrefix() + ":" + account;
			Long count = redisTemplate.opsForValue().increment(accountFailKey);
			if (count != null && count == 1) {
				redisTemplate.expire(accountFailKey, properties.getFailLimit().getAccount().getLockDurationMinutes(), TimeUnit.MINUTES);
			}

			// 检查是否需要锁定账户
			if (count != null && count >= properties.getFailLimit().getAccount().getMaxFailCount()) {
				String lockKey = properties.getFailLimit().getAccount().getKeyPrefix() + ":lock:" + account;
				redisTemplate.opsForValue().set(lockKey, "1", properties.getFailLimit().getAccount().getLockDurationMinutes(), TimeUnit.MINUTES);
				log.warn("账户 {} 登录失败次数过多，已被锁定", account);
			}
		}

		// 记录 IP 失败次数
		if (ip != null && !ip.isEmpty()) {
			String ipFailKey = properties.getFailLimit().getIp().getKeyPrefix() + ":" + ip;
			Long count = redisTemplate.opsForValue().increment(ipFailKey);
			if (count != null && count == 1) {
				redisTemplate.expire(ipFailKey, properties.getFailLimit().getIp().getLockDurationMinutes(), TimeUnit.MINUTES);
			}

			// 检查是否需要锁定 IP
			if (count != null && count >= properties.getFailLimit().getIp().getMaxFailCount()) {
				String lockKey = properties.getFailLimit().getIp().getKeyPrefix() + ":lock:" + ip;
				redisTemplate.opsForValue().set(lockKey, "1", properties.getFailLimit().getIp().getLockDurationMinutes(), TimeUnit.MINUTES);
				log.warn("IP {} 登录失败次数过多，已被锁定", ip);
			}
		}
	}

	/**
	 * 清除登录失败记录（登录成功时调用）
	 * @param account 账户标识
	 * @param ip IP地址
	 */
	public void clearLoginFailure(String account, String ip) {
		// 清除账户失败记录
		if (account != null && !account.isEmpty()) {
			String accountFailKey = properties.getFailLimit().getAccount().getKeyPrefix() + ":" + account;
			redisTemplate.delete(accountFailKey);
		}

		// 清除 IP 失败记录
		if (ip != null && !ip.isEmpty()) {
			String ipFailKey = properties.getFailLimit().getIp().getKeyPrefix() + ":" + ip;
			redisTemplate.delete(ipFailKey);
		}
	}

	/**
	 * IP 限流检查
	 * @param ip IP地址
	 * @return 限流结果
	 */
	public RateLimitResult checkIpLimit(String ip) {
		// 检查分钟级限制
		String minuteKey = properties.getIpLimit().getKeyPrefix() + ":" + ip + ":minute";
		RateLimitResult minuteResult = checkSimpleLimit(minuteKey, properties.getIpLimit().getMaxRequestsPerMinute(), 60);
		if (!minuteResult.isAllowed()) {
			return minuteResult;
		}

		// 检查小时级限制
		String hourKey = properties.getIpLimit().getKeyPrefix() + ":" + ip + ":hour";
		return checkSimpleLimit(hourKey, properties.getIpLimit().getMaxRequestsPerHour(), 3600);
	}

	/**
	 * 全局限流检查
	 * @return 限流结果
	 */
	public RateLimitResult checkGlobalLimit() {
		String key = properties.getGlobalLimit().getKeyPrefix();
		return checkSimpleLimit(key, properties.getGlobalLimit().getMaxRequestsPerSecond(), 1);
	}

	/**
	 * 简单限流检查（固定窗口）
	 * @param key Redis key
	 * @param maxRequests 最大请求数
	 * @param timeWindowSeconds 时间窗口（秒）
	 * @return 限流结果
	 */
	private RateLimitResult checkSimpleLimit(String key, Integer maxRequests, Integer timeWindowSeconds) {
		Long count = redisTemplate.opsForValue().increment(key);
		if (count != null && count == 1) {
			redisTemplate.expire(key, timeWindowSeconds, TimeUnit.SECONDS);
		}

		if (count != null && count <= maxRequests) {
			return new RateLimitResult(true, 0L, maxRequests - count);
		} else {
			Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
			return new RateLimitResult(false, ttl != null ? ttl : timeWindowSeconds, 0L);
		}
	}

	/**
	 * 获取滑动窗口限流脚本
	 */
	private String getThrottleScript() {
		// 这里简化实现，实际应该从文件读取
		return """
				-- 滑动窗口限流算法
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
				""";
	}

	/**
	 * 限流结果
	 */
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class RateLimitResult {
		/**
		 * 是否允许通过
		 */
		private boolean allowed;

		/**
		 * 剩余时间（秒）
		 */
		private Long remainingTime;

		/**
		 * 剩余次数
		 */
		private Long remainingCount;
	}
}