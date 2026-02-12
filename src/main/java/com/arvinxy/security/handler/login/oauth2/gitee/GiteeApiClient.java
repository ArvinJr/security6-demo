package com.arvinxy.security.handler.login.oauth2.gitee;

import com.arvinxy.properties.SecurityProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.net.URIBuilder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * @author arvin
 * @date 2026/02/02
 */
@Component
@RequiredArgsConstructor
public class GiteeApiClient {

	private final SecurityProperties securityProperties;
	private final ObjectMapper objectMapper;
	private final CloseableHttpClient httpClient;

	public String getTokenByCode(String code) throws URISyntaxException, IOException, HttpException {
		final URI uri = new URIBuilder("https://gitee.com/oauth/token")
				.addParameter("grant_type", "authorization_code")
				.addParameter("code", code)
				.addParameter("client_id", securityProperties.getNamedOauth("GITEE").getClientId())
				.addParameter("redirect_uri", securityProperties.getNamedOauth("GITEE").getRedirectUri())
				.addParameter("client_secret", securityProperties.getNamedOauth("GITEE").getClientSecret())
				.build();
		final HttpPost httpPost = new HttpPost(uri);

		final String responseJson = httpClient.execute(httpPost, resp -> EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8));
		final Map<String, ?> responseMap = objectMapper.readValue(responseJson, new TypeReference<>() {
		});
		final Object accessToken = responseMap.get("access_token");
		if (accessToken == null) {
			throw new HttpException("获取Gitee Token失败!");
		}
		return accessToken.toString();
	}

	public Map<String, String> getUserInfo(String accessToken) throws IOException, URISyntaxException, HttpException {
		final URI uri = new URIBuilder("https://gitee.com/api/v5/user")
				.addParameter("access_token", accessToken)
				.build();
		final HttpGet httpGet = new HttpGet(uri);

		final String responseJson = httpClient.execute(httpGet, resp -> EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8));
		final Map<String, ?> responseMap = objectMapper.readValue(responseJson, new TypeReference<>() {
		});
		final Object openId = responseMap.get("id");
		if (openId == null) {
			throw new HttpException("获取Gitee用户信息失败!");
		}
		return Map.of("openId", openId.toString(),
				"nickname", responseMap.get("login").toString());
	}
}
