package com.arvinxy.security.handler.login.oauth2.gitee;

import com.arvinxy.commons.BaseException;
import com.arvinxy.properties.SecurityProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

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

	private final RestTemplate restTemplate = new RestTemplate();

	public String getTokenByCode(String code) throws JsonProcessingException {
		final String url = "https://gitee.com/oauth/token?grant_type=authorization_code"
				+ "&code=" + code
				+ "&client_id=" + securityProperties.getNamedOauth("GITEE").getClientId()
				+ "&redirect_uri=" + securityProperties.getNamedOauth("GITEE").getRedirectUri()
				+ "&client_secret=" + securityProperties.getNamedOauth("GITEE").getClientSecret();
		final String responseJson = sendPostRequest(url, null);
		final Map<String, ?> responseMap = objectMapper.readValue(responseJson, new TypeReference<>() {
		});

		final Object accessToken = responseMap.get("access_token");
		if (accessToken == null) {
			throw new BaseException("获取Gitee Token失败!");
		}
		return accessToken.toString();
	}

	public Map<String, String> getUserInfo(String accessToken) throws JsonProcessingException {
		final String responseJson = sendGetRequest("https://gitee.com/api/v5/user?access_token=" + accessToken);
		final Map<String, ?> responseMap = objectMapper.readValue(responseJson, new TypeReference<>() {
		});

		final Object openId = responseMap.get("id");
		if (openId == null) {
			throw new BaseException("获取Gitee用户信息失败!");
		}

		return Map.of("openId", openId.toString(),
				"nickname", responseMap.get("login").toString());
	}

	private String sendPostRequest(String url, Map<String, ?> body) {
		final HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		final HttpEntity<Map<String, ?>> requestEntity = new HttpEntity<>(body, headers);

		final ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
		return response.getBody();
	}

	private String sendGetRequest(String url) {
		final HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		final HttpEntity<?> requestEntity = new HttpEntity<>(headers);

		final ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, requestEntity, String.class);
		return response.getBody();
	}
}
