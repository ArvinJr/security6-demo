package com.arvinxy.config;

import com.arvinxy.properties.ConfigProperties;
import io.github.arvinjr.leaf.IDGen;
import io.github.arvinjr.leaf.snowflake.SnowflakeIDGenImpl;
import lombok.RequiredArgsConstructor;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 核心配置
 * TODO 抽离成AutoConfig
 *
 * @author arvin
 * @date 2026/02/06
 */
@Configuration
@RequiredArgsConstructor
public class CoreConfig {

	@Bean
	@ConditionalOnProperty(prefix = "core.config", name = "worker-id")
	public IDGen idGenWithWorkerId(ConfigProperties configProperties) {
		return new SnowflakeIDGenImpl(configProperties.getWorkerId());
	}

	@Bean
	@ConditionalOnProperty(prefix = "core.config", name = "worker-id", matchIfMissing = true)
	public IDGen idGenWithoutWorkerId() {
		return new SnowflakeIDGenImpl();
	}

	@Bean
	@ConditionalOnClass(CloseableHttpClient.class)
	@ConditionalOnMissingBean(CloseableHttpClient.class)
	@ConditionalOnProperty(prefix = "core.config", name = "http-client", matchIfMissing = true)
	public CloseableHttpClient httpClient(ConfigProperties configProperties) {
		final PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
		// 最大连接数
		connectionManager.setMaxTotal(configProperties.getHttpClient().getMaxTotal());
		// 每个路由默认最大连接数
		connectionManager.setDefaultMaxPerRoute(configProperties.getHttpClient().getDefaultMaxPerRoute());

		return HttpClients.custom()
				.setConnectionManager(connectionManager)
				.build();
	}

}
