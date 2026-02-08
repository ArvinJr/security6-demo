package com.arvinxy.config;

import com.arvinxy.properties.ConfigProperties;
import io.github.arvinjr.leaf.IDGen;
import io.github.arvinjr.leaf.snowflake.SnowflakeIDGenImpl;
import lombok.RequiredArgsConstructor;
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

}
