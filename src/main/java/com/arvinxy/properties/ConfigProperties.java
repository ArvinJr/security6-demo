package com.arvinxy.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 核心配置项
 *
 * @author arvin
 * @date 2026/02/06
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "core.config")
public class ConfigProperties {

	/**
	 * 工作ID 用于leaf生成器
	 */
	private String workerId;

	/**
	 * http 客户端配置
	 */
	private HttpClient httpClient = new HttpClient();

	@Data
	public static class HttpClient {
		/**
		 * 最大连接数
		 */
		private Integer maxTotal = 50;

		/**
		 * 每个路由的默认最大连接数
		 */
		private Integer defaultMaxPerRoute = 20;
	}

}
