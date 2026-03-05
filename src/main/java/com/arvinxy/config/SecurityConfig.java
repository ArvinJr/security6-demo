package com.arvinxy.config;

import com.arvinxy.properties.SecurityProperties;
import com.arvinxy.security.handler.login.LoginFailHandler;
import com.arvinxy.security.handler.login.LoginSuccessHandler;
import com.arvinxy.security.handler.login.oauth2.gitee.GiteeAuthenticationFilter;
import com.arvinxy.security.handler.login.oauth2.gitee.GiteeAuthenticationProvider;
import com.arvinxy.security.handler.login.sms.SmsAuthenticationFilter;
import com.arvinxy.security.handler.login.sms.SmsAuthenticationProvider;
import com.arvinxy.security.handler.login.username.UsernameAuthenticationFilter;
import com.arvinxy.security.handler.login.username.UsernameAuthenticationProvider;
import com.arvinxy.security.handler.ratelimit.RateLimitFilter;
import com.arvinxy.security.handler.resource.jwt.JwtAuthenticationFilter;
import com.arvinxy.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

	private void commonHttpSetting(HttpSecurity http) throws Exception {
		http.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				.sessionManagement(AbstractHttpConfigurer::disable)
				.csrf(AbstractHttpConfigurer::disable)
				.requestCache(AbstractHttpConfigurer::disable)
				.anonymous(AbstractHttpConfigurer::disable);
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	@Order(Ordered.HIGHEST_PRECEDENCE)
	public SecurityFilterChain loginFilterChain(HttpSecurity http,
	                                            LoginSuccessHandler loginSuccessHandler,
	                                            LoginFailHandler loginFailHandler,
	                                            UsernameAuthenticationProvider usernameAuthenticationProvider,
	                                            SmsAuthenticationProvider smsAuthenticationProvider,
	                                            GiteeAuthenticationProvider giteeAuthenticationProvider,
	                                            RateLimitFilter rateLimitFilter) throws Exception {
		commonHttpSetting(http);

		final String usernameLoginPath = "/user/login/username";
		final String smsLoginPath = "/user/login/sms";

		// 限制当前配置作用的uri
		http.securityMatcher("/user/login/*")
				.authorizeHttpRequests(request -> request.anyRequest().authenticated());

		// 添加限流过滤器（必须在登录过滤器之前）
		http.addFilterBefore(rateLimitFilter, LogoutFilter.class);

		// 添加一个【用户名、密码】登录方式
		final UsernameAuthenticationFilter usernameAuthenticationFilter = new UsernameAuthenticationFilter(
				usernameLoginPath,
				usernameAuthenticationProvider,
				loginSuccessHandler,
				loginFailHandler);
		http.addFilterBefore(usernameAuthenticationFilter, LogoutFilter.class);

		// 添加一个【短信】登录方式
		final SmsAuthenticationFilter smsAuthenticationFilter = new SmsAuthenticationFilter(
				smsLoginPath,
				smsAuthenticationProvider,
				loginSuccessHandler,
				loginFailHandler);
		http.addFilterBefore(smsAuthenticationFilter, LogoutFilter.class);

		// 添加一个【Gitee】登录方式
		final GiteeAuthenticationFilter giteeAuthenticationFilter = new GiteeAuthenticationFilter(
				"/user/login/gitee",
				giteeAuthenticationProvider,
				loginSuccessHandler,
				loginFailHandler);
		http.addFilterBefore(giteeAuthenticationFilter, LogoutFilter.class);

		return http.build();
	}

	@Bean
	@Order(1)
	public SecurityFilterChain staticResourcesFilterChain(HttpSecurity http, SecurityProperties securityProperties) throws Exception {
		commonHttpSetting(http);

		return http.securityMatcher(securityProperties.getPermitAllUris().toArray(String[]::new))
				.authorizeHttpRequests(request -> request.anyRequest().permitAll())
				.build();
	}

	@Bean
	@Order(Ordered.LOWEST_PRECEDENCE)
	public SecurityFilterChain defaultFilterChain(HttpSecurity http, JwtUtils jwtUtils) throws Exception {
		commonHttpSetting(http);

		return http.securityMatcher("/**")
				.authorizeHttpRequests(request -> request.anyRequest()
						.authenticated())
				.addFilterBefore(new JwtAuthenticationFilter(jwtUtils), UsernamePasswordAuthenticationFilter.class)
				.build();
	}
}
