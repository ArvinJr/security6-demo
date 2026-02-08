package com.arvinxy.security.handler.login;

import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * 认证过滤器抽象基类，主要职责为提取当前登陆方式的认证信息
 * 用于简化配置
 *
 * @author arvin
 * @date 2026/02/04
 */
public abstract class AbstractAuthenticationFilter extends AbstractAuthenticationProcessingFilter {


	/**
	 * 用于在 {@link org.springframework.security.web.SecurityFilterChain} 中使用的构造函数
	 *
	 * @param requestUrl                   请求地址
	 * @param authenticationProvider       认证提供者，主要职责为具体的登陆认证逻辑
	 * @param authenticationSuccessHandler 认证成功处理器
	 * @param authenticationFailureHandler 认证失败处理器
	 */
	protected AbstractAuthenticationFilter(String requestUrl,
	                                       AuthenticationProvider authenticationProvider,
	                                       AuthenticationSuccessHandler authenticationSuccessHandler,
	                                       AuthenticationFailureHandler authenticationFailureHandler) {
		super(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, requestUrl));
		setAuthenticationManager(new ProviderManager(authenticationProvider));
		setAuthenticationSuccessHandler(authenticationSuccessHandler);
		setAuthenticationFailureHandler(authenticationFailureHandler);
	}

}
