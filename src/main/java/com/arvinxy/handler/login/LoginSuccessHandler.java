package com.arvinxy.handler.login;

import com.arvinxy.commons.BaseException;
import com.arvinxy.config.CoreProperties;
import com.arvinxy.domain.Result;
import com.arvinxy.service.JwtService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AbstractAuthenticationTargetUrlRequestHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Component
@RequiredArgsConstructor
public class LoginSuccessHandler extends AbstractAuthenticationTargetUrlRequestHandler implements AuthenticationSuccessHandler {

	private final JwtService jwtService;
	private final CoreProperties coreProperties;

	private final ObjectMapper objectMapper;

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
		final Object principal = authentication.getPrincipal();
		if (principal == null || !(principal instanceof UserLoginInfo)) {
			throw new BaseException("登录成功但是用用户信息封装异常");
		}
		final UserLoginInfo currentUser = (UserLoginInfo) principal;
		currentUser.setSessionId(UUID.randomUUID().toString());

		final Map<String, Object> responseData = new HashMap<>();
		responseData.put("token", generateToken(currentUser));
		responseData.put("refreshToken", generateRefreshToken(currentUser));

		// TODO 三方登录专用，待确认
		final Object details = authentication.getDetails();
		if (details instanceof Map) {
			final Map<String, ?> detailsMap = (Map<String, ?>) details;
			responseData.putAll(detailsMap);
		}

		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		final Result<Map<String, Object>> result = Result.data("登录成功", responseData);

		final PrintWriter writer = response.getWriter();
		writer.print(new Gson().toJson(result));
		writer.flush();
		writer.close();
	}

	private String generateToken(UserLoginInfo currentUser) {
		final long expiredTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(coreProperties.getTokenExpireMinutes());
		currentUser.setExpiredTime(expiredTime);
		return jwtService.createJwt(currentUser.getUserId().toString(),
				objectMapper.convertValue(currentUser, new TypeReference<>() {
				}),
				expiredTime);
	}

	private String generateRefreshToken(UserLoginInfo currentUser) {
		final long expiredTime = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(coreProperties.getRefreshTokenExpireDays());
		currentUser.setExpiredTime(expiredTime);
		return jwtService.createJwt(currentUser.getUserId().toString(),
				objectMapper.convertValue(currentUser, new TypeReference<>() {
				}),
				expiredTime);
	}
}
