package com.arvinxy.security.handler.resource.jwt;

import com.arvinxy.enums.RespCode;
import com.arvinxy.security.domain.UserLoginInfo;
import com.arvinxy.utils.JwtUtils;
import com.google.gson.Gson;
import io.jsonwebtoken.ExpiredJwtException;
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
 * jwt 请求头解析
 *
 * @author arvin
 * @date 2026/02/01
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtUtils jwtUtils;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		log.debug("jwt 登录");

		// 提取请求数据
		String jwtToken = request.getHeader("Authorization");
		if (!StringUtils.hasLength(jwtToken) || !jwtToken.startsWith("Bearer ")) {
			log.error("请求 {} 未携带token", request.getRequestURI());
			handleException(response, RespCode.BAD_REQUEST);
			return;
		}
		jwtToken = jwtToken.substring(7);

		try {
			// TODO 1. 检查用户登录态
			// TODO 2. 获取用户的权限信息，并通过UserLoginInfo子类构建
			final UserLoginInfo userLoginInfo = jwtUtils.parseJwtT(jwtToken, UserLoginInfo.class);
			final JwtAuthentication authentication = new JwtAuthentication();
			authentication.setJwtToken(jwtToken);
			authentication.setAuthenticated(true);
			authentication.setCurrentUser(userLoginInfo);
			SecurityContextHolder.getContext().setAuthentication(authentication);
		} catch (ExpiredJwtException e) {
			handleException(response, RespCode.EXPIRED);
			return;
		} catch (Exception e) {
			handleException(response, RespCode.UNAUTHORIZED);
			return;
		}

		filterChain.doFilter(request, response);
	}

	private void handleException(HttpServletResponse response, RespCode respCode) throws IOException {
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);

		final PrintWriter writer = response.getWriter();
		writer.print(new Gson().toJson(respCode.toResp()));
		writer.flush();
		writer.close();
	}
}
