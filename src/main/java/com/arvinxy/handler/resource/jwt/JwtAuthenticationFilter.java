package com.arvinxy.handler.resource.jwt;

import com.arvinxy.commons.BaseException;
import com.arvinxy.handler.login.UserLoginInfo;
import com.arvinxy.service.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * jwt 数据解析
 *
 * @author arvin
 * @date 2026/02/01
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		log.debug("jwt 登录");

		// 提取请求数据
		String jwtToken = request.getHeader("Authorization");
		if (!StringUtils.hasLength(jwtToken) || !jwtToken.startsWith("Bearer ")) {
			throw new BaseException("JWT token is missing", "miss.token", HttpStatus.BAD_REQUEST);
		}
		jwtToken = jwtToken.substring(7);

		try {
			final UserLoginInfo userLoginInfo = jwtService.parseJwtT(jwtToken, UserLoginInfo.class);
			final JwtAuthentication authentication = new JwtAuthentication();
			authentication.setJwtToken(jwtToken);
			authentication.setAuthenticated(true);
			authentication.setCurrentUser(userLoginInfo);
			SecurityContextHolder.getContext().setAuthentication(authentication);
		} catch (ExpiredJwtException e) {
			throw new BaseException("JWT过期", "token.expired", HttpStatus.UNAUTHORIZED, e);
		} catch (Exception e) {
			throw new BaseException("JWT无效", "token.invalid", HttpStatus.UNAUTHORIZED, e);
		}

		filterChain.doFilter(request, response);
	}
}
