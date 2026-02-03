package com.arvinxy.config;

import com.arvinxy.handler.login.LoginFailHandler;
import com.arvinxy.handler.login.LoginSuccessHandler;
import com.arvinxy.handler.login.oauth2.gitee.GiteeAuthenticationFilter;
import com.arvinxy.handler.login.oauth2.gitee.GiteeAuthenticationProvider;
import com.arvinxy.handler.login.sms.SmsAuthenticationFilter;
import com.arvinxy.handler.login.sms.SmsAuthenticationProvider;
import com.arvinxy.handler.login.username.UsernameAuthenticationFilter;
import com.arvinxy.handler.login.username.UsernameAuthenticationProvider;
import com.arvinxy.handler.resource.jwt.JwtAuthenticationFilter;
import com.arvinxy.handler.resource.openapi.OpenApiAuthenticationFilter;
import com.arvinxy.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.util.List;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
	
	private final LoginSuccessHandler loginSuccessHandler;
	private final LoginFailHandler loginFailHandler;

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
	public SecurityFilterChain loginFilterChain(HttpSecurity http,
	                                            UsernameAuthenticationProvider usernameAuthenticationProvider,
	                                            SmsAuthenticationProvider smsAuthenticationProvider,
	                                            GiteeAuthenticationProvider giteeAuthenticationProvider) throws Exception {
		commonHttpSetting(http);

		final String usernameLoginPath = "/user/login/username";
		final String smsLoginPath = "/user/login/sms";

		// 限制当前配置作用的uri
		http.securityMatcher("/user/login/*")
				.authorizeHttpRequests(request -> request.anyRequest().authenticated());

		// 添加一个【用户名、密码】登录方式
		final UsernameAuthenticationFilter usernameAuthenticationFilter = new UsernameAuthenticationFilter(
				PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, usernameLoginPath),
				new ProviderManager(List.of(usernameAuthenticationProvider)),
				loginSuccessHandler,
				loginFailHandler);
		// final UsernameAuthenticationFilter usernameAuthenticationFilter = new UsernameAuthenticationFilter(
		// 		PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, usernameLoginPath),
		// 		new ProviderManager(List.of(usernameAuthenticationProvider)));
		http.addFilterBefore(usernameAuthenticationFilter, LogoutFilter.class);

		// 添加一个【短信】登录方式
		final SmsAuthenticationFilter smsAuthenticationFilter = new SmsAuthenticationFilter(
				PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, smsLoginPath),
				new ProviderManager(List.of(smsAuthenticationProvider)),
				loginSuccessHandler,
				loginFailHandler);
		http.addFilterBefore(smsAuthenticationFilter, LogoutFilter.class);

		// 添加一个【Gitee】登录方式
		final GiteeAuthenticationFilter giteeAuthenticationFilter = new GiteeAuthenticationFilter(
				PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/user/login/gitee"),
				new ProviderManager(List.of(giteeAuthenticationProvider)),
				loginSuccessHandler,
				loginFailHandler);
		http.addFilterBefore(giteeAuthenticationFilter, LogoutFilter.class);

		return http.build();
	}

	@Bean
	public SecurityFilterChain business1ApiFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
		commonHttpSetting(http);

		return http.securityMatcher("/open-api/business-1")
				.authorizeHttpRequests(request -> request.anyRequest().authenticated())
				.addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
				.build();
	}

	@Bean
	public SecurityFilterChain business2ApiFilterChain(HttpSecurity http) throws Exception {
		commonHttpSetting(http);

		return http.securityMatcher("/open-api/business-2")
				.authorizeHttpRequests(request -> request.anyRequest().authenticated())
				.addFilterBefore(new OpenApiAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
				.build();
	}

	@Bean
	public SecurityFilterChain business3ApiFilterChain(HttpSecurity http) throws Exception {
		commonHttpSetting(http);

		return http.securityMatcher("/open-api/business-3")
				.authorizeHttpRequests(request -> request.anyRequest().permitAll())
				.build();
	}
}
