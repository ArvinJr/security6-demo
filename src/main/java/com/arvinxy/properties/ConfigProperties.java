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

}
