package com.arvinxy.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录相关配置项
 *
 * @author arvin
 * @date 2026/02/01
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "core.login")
public class SecurityProperties {

	/**
	 * token 过期时间，单位：分钟
	 */
	private Long tokenExpireMinutes = 10L;

	/**
	 * 刷新 token 过期时间，单位：天
	 */
	private Long refreshTokenExpireDays = 30L;

	/**
	 * 不需要认证的uri
	 */
	private List<String> permitAllUris = new ArrayList<>();

	private Jwt jwt = new Jwt();
	// private final Map<String, Jwt> jwt = new HashMap<>();

	private Map<String, Oauth> oauth = new HashMap<>();

	@Data
	public static class Jwt {
		/**
		 * 私钥
		 */
		private String privateKey;

		/**
		 * 公钥
		 */
		private String publicKey;
	}

	@Data
	public static class Oauth {
		private String clientId;
		private String clientSecret;
		private String redirectUri;
	}

	public Oauth getNamedOauth(String provider) {
		return oauth.get(provider);
	}

}
