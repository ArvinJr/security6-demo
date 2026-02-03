package com.arvinxy.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "login")
public class CoreProperties {

	private Long tokenExpireMinutes = 10L;
	private Long refreshTokenExpireDays = 30L;

	private Jwt jwt = new Jwt();
	// private final Map<String, Jwt> jwt = new HashMap<>();
	private Gitee gitee = new Gitee();

	@Data
	public static class Jwt {
		private String privateKey;
		private String publicKey;
	}

	@Data
	public static class Gitee {
		private String clientId;
		private String clientSecret;
		private String redirectUri;
	}

}
