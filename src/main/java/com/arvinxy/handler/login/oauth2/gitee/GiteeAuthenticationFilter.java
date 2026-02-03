package com.arvinxy.handler.login.oauth2.gitee;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.io.IOException;

/**
 * gitee 登录的鉴权过滤器
 *
 * @author arvin
 * @date 2026/02/01
 */
@Slf4j
public class GiteeAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

	public GiteeAuthenticationFilter(RequestMatcher pathRequestMatcher,
	                                 AuthenticationManager authenticationManager,
	                                 AuthenticationSuccessHandler authenticationSuccessHandler,
	                                 AuthenticationFailureHandler authenticationFailureHandler) {
		super(pathRequestMatcher);
		setAuthenticationManager(authenticationManager);
		setAuthenticationSuccessHandler(authenticationSuccessHandler);
		setAuthenticationFailureHandler(authenticationFailureHandler);
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException, ServletException {
		log.debug("gitee 登录");

		// 提取请求数据
		final JsonObject requestData = JsonParser.parseReader(request.getReader()).getAsJsonObject();
		final String code = requestData.get("code").getAsString();

		// 封装成spring security需要的对象
		final GiteeAuthentication authentication = new GiteeAuthentication();
		authentication.setCode(code);
		authentication.setAuthenticated(false);

		// 开始登录认证
		return getAuthenticationManager().authenticate(authentication);
	}
}
