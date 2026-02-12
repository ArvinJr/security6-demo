package com.arvinxy.security.handler.resource.openapi;

import com.arvinxy.enums.RespCode;
import com.arvinxy.security.domain.OpenApiLoginInfo;
import com.google.gson.Gson;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * 第三方系统认证
 *
 * @author arvin
 * @date 2026/02/01
 */
@Slf4j
@RequiredArgsConstructor
public class OpenApiAuthenticationFilter extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		log.debug("openapi 登录");

		// 提取请求数据
		String appId = request.getHeader("x-app-id");
		if (!StringUtils.hasLength(appId)) {
			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);

			final PrintWriter writer = response.getWriter();
			writer.print(new Gson().toJson(RespCode.BAD_REQUEST.toResp()));
			writer.flush();
			writer.close();
		}

		// TODO 认证 appid 信息

		final OpenApiAuthentication authentication = new OpenApiAuthentication();

		final OpenApiLoginInfo userLoginInfo = new OpenApiLoginInfo();
		userLoginInfo.setAppId(appId);
		userLoginInfo.setMerchantName("第三方系统商户名称");

		authentication.setAuthenticated(true);
		authentication.setCurrentUser(userLoginInfo);
		SecurityContextHolder.getContext().setAuthentication(authentication);

		filterChain.doFilter(request, response);
	}
}
