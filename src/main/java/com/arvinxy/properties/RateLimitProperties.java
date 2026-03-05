package com.arvinxy.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 限流配置属性
 *
 * @author arvin
 * @date 2026/02/13
 */
@Data
@Component
@ConfigurationProperties(prefix = "core.login.rate-limit")
public class RateLimitProperties {

	/**
	 * 是否启用限流
	 */
	private Boolean enabled = true;

	/**
	 * 防抖配置
	 */
	private Debounce debounce = new Debounce();

	/**
	 * 节流配置
	 */
	private Throttle throttle = new Throttle();

	/**
	 * 失败次数限制
	 */
	private FailLimit failLimit = new FailLimit();

	/**
	 * IP 限制
	 */
	private IpLimit ipLimit = new IpLimit();

	/**
	 * 全局限制
	 */
	private GlobalLimit globalLimit = new GlobalLimit();

	/**
	 * 防抖配置
	 */
	@Data
	public static class Debounce {
		/**
		 * 是否启用
		 */
		private Boolean enabled = true;

		/**
		 * 防抖时间窗口（毫秒）
		 */
		private Long timeoutMs = 1000L;

		/**
		 * Redis key 前缀
		 */
		private String keyPrefix = "debounce:login";
	}

	/**
	 * 节流配置
	 */
	@Data
	public static class Throttle {
		/**
		 * 是否启用
		 */
		private Boolean enabled = true;

		/**
		 * 时间窗口（秒）
		 */
		private Integer timeWindowSeconds = 60;

		/**
		 * 最大请求数
		 */
		private Integer maxRequests = 5;

		/**
		 * Redis key 前缀
		 */
		private String keyPrefix = "throttle:login";
	}

	/**
	 * 失败次数限制
	 */
	@Data
	public static class FailLimit {
		/**
		 * 是否启用
		 */
		private Boolean enabled = true;

		/**
		 * 账户限制
		 */
		private Account account = new Account();

		/**
		 * IP 限制
		 */
		private Ip ip = new Ip();

		@Data
		public static class Account {
			/**
			 * 最大失败次数
			 */
			private Integer maxFailCount = 5;

			/**
			 * 锁定时长（分钟）
			 */
			private Integer lockDurationMinutes = 30;

			/**
			 * Redis key 前缀
			 */
			private String keyPrefix = "fail:account";
		}

		@Data
		public static class Ip {
			/**
			 * 最大失败次数
			 */
			private Integer maxFailCount = 10;

			/**
			 * 锁定时长（分钟）
			 */
			private Integer lockDurationMinutes = 60;

			/**
			 * Redis key 前缀
			 */
			private String keyPrefix = "fail:ip";
		}
	}

	/**
	 * IP 限制
	 */
	@Data
	public static class IpLimit {
		/**
		 * 是否启用
		 */
		private Boolean enabled = true;

		/**
		 * 每分钟最大请求数
		 */
		private Integer maxRequestsPerMinute = 20;

		/**
		 * 每小时最大请求数
		 */
		private Integer maxRequestsPerHour = 100;

		/**
		 * Redis key 前缀
		 */
		private String keyPrefix = "ip:limit";
	}

	/**
	 * 全局限制
	 */
	@Data
	public static class GlobalLimit {
		/**
		 * 是否启用
		 */
		private Boolean enabled = true;

		/**
		 * 每秒最大请求数
		 */
		private Integer maxRequestsPerSecond = 100;

		/**
		 * Redis key 前缀
		 */
		private String keyPrefix = "global:limit";
	}
}