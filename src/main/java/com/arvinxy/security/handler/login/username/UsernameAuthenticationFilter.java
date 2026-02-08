package com.arvinxy.security.handler.login.username;

import com.arvinxy.security.handler.login.AbstractAuthenticationFilter;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;

/**
 * 用户名密码登录的鉴权过滤器
 *
 * @author arvin
 * @date 2026/02/01
 */
@Slf4j
public class UsernameAuthenticationFilter extends AbstractAuthenticationFilter {

	public UsernameAuthenticationFilter(String requestUrl,
	                                    AuthenticationProvider authenticationProvider,
	                                    AuthenticationSuccessHandler authenticationSuccessHandler,
	                                    AuthenticationFailureHandler authenticationFailureHandler) {
		super(requestUrl, authenticationProvider, authenticationSuccessHandler, authenticationFailureHandler);
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException, ServletException {
		log.debug("开始用户名密码登录");

		// 提取请求数据
		final JsonObject requestData = JsonParser.parseReader(request.getReader()).getAsJsonObject();
		final String username = requestData.get("username").getAsString();
		final String password = requestData.get("password").getAsString();

		// 封装成spring security需要的对象
		final UsernameAuthentication authentication = new UsernameAuthentication();
		authentication.setUsername(username);
		authentication.setPassword(password);
		authentication.setAuthenticated(false);

		// 开始登录认证
		return getAuthenticationManager().authenticate(authentication);
	}
}
