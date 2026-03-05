package com.arvinxy.security.handler.login;

import com.arvinxy.enums.RespCode;
import com.arvinxy.utils.RateLimitUtils;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * 登录失败处理器
 *
 * @author arvin
 * @date 2026/02/01
 */
@Component
@RequiredArgsConstructor
public class LoginFailHandler implements AuthenticationFailureHandler {

	private final RateLimitUtils rateLimitUtils;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
		// 记录失败次数
		recordLoginFailure(request);

		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);

		final PrintWriter writer = response.getWriter();
		writer.print(new Gson().toJson(RespCode.BAD_REQUEST.toResp()));
		writer.flush();
		writer.close();
	}

	/**
	 * 记录登录失败
	 */
	private void recordLoginFailure(HttpServletRequest request) {
		String account = extractAccount(request);
		String ip = getClientIp(request);
		rateLimitUtils.recordLoginFailure(account, ip);
	}

	/**
	 * 从请求中提取账户信息
	 */
	private String extractAccount(HttpServletRequest request) {
		try {
			BufferedReader reader = request.getReader();
			StringBuilder sb = new StringBuilder();
			String line;
			while ((line = reader.readLine()) != null) {
				sb.append(line);
			}
			String body = sb.toString();

			// 简单解析 JSON，提取 username 或 phone
			if (body.contains("\"username\"")) {
				int start = body.indexOf("\"username\":\"") + 12;
				int end = body.indexOf("\"", start);
				if (end > start) {
					return body.substring(start, end);
				}
			} else if (body.contains("\"phone\"")) {
				int start = body.indexOf("\"phone\":\"") + 9;
				int end = body.indexOf("\"", start);
				if (end > start) {
					return body.substring(start, end);
				}
			}
		} catch (Exception e) {
			// 忽略解析异常
		}
		return null;
	}

	/**
	 * 获取客户端IP
	 */
	private String getClientIp(HttpServletRequest request) {
		String ip = request.getHeader("X-Forwarded-For");
		if (ip != null && !"unknown".equalsIgnoreCase(ip)) {
			return ip.split(",")[0].trim();
		}
		ip = request.getHeader("X-Real-IP");
		if (ip != null && !"unknown".equalsIgnoreCase(ip)) {
			return ip;
		}
		return request.getRemoteAddr();
	}
}
