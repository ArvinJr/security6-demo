package com.arvinxy.security.handler.ratelimit;

import com.arvinxy.enums.RespCode;
import com.arvinxy.exception.RateLimitException;
import com.arvinxy.properties.RateLimitProperties;
import com.arvinxy.utils.RateLimitUtils;
import com.google.gson.Gson;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * 登录接口限流过滤器
 *
 * @author arvin
 * @date 2026/02/13
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

	private final RateLimitUtils rateLimitUtils;
	private final RateLimitProperties properties;

	@Override
	protected void doFilterInternal(HttpServletRequest request,
								   HttpServletResponse response,
								   FilterChain filterChain) throws ServletException, IOException {

		// 只处理登录请求
		if (!isLoginRequest(request)) {
			filterChain.doFilter(request, response);
			return;
		}

		if (!properties.getEnabled()) {
			filterChain.doFilter(request, response);
			return;
		}

		try {
			// 获取请求信息
			String requestId = getRequestId(request);
			String clientIp = getClientIp(request);

			log.debug("登录请求 - RequestId: {}, IP: {}", requestId, clientIp);

			// 1. 防抖检查
			if (properties.getDebounce().getEnabled()) {
				checkDebounce(requestId);
			}

			// 2. 节流检查
			if (properties.getThrottle().getEnabled()) {
				checkThrottle(clientIp);
			}

			// 3. 失败次数限制检查
			if (properties.getFailLimit().getEnabled()) {
				checkFailLimit(clientIp);
			}

			// 4. IP限制检查
			if (properties.getIpLimit().getEnabled()) {
				checkIpLimit(clientIp);
			}

			// 5. 全局限流检查
			if (properties.getGlobalLimit().getEnabled()) {
				checkGlobalLimit();
			}

			// 继续执行后续 Filter
			filterChain.doFilter(request, response);

		} catch (RateLimitException e) {
			handleRateLimitException(response, e);
		}
	}

	/**
	 * 判断是否为登录请求
	 */
	private boolean isLoginRequest(HttpServletRequest request) {
		String uri = request.getRequestURI();
		return uri.startsWith("/user/login/");
	}

	/**
	 * 防抖检查
	 */
	private void checkDebounce(String requestId) {
		String key = properties.getDebounce().getKeyPrefix() + ":" + requestId;
		boolean allowed = rateLimitUtils.checkDebounce(key);
		if (!allowed) {
			log.debug("防抖检查失败 - RequestId: {}", requestId);
			throw new RateLimitException(RespCode.REPEAT_SUBMIT);
		}
	}

	/**
	 * 节流检查
	 */
	private void checkThrottle(String clientIp) {
		String key = properties.getThrottle().getKeyPrefix() + ":" + clientIp;
		RateLimitUtils.RateLimitResult result = rateLimitUtils.checkThrottle(key);
		if (!result.isAllowed()) {
			log.debug("节流检查失败 - IP: {}, 剩余时间: {}秒", clientIp, result.getRemainingTime());
			throw new RateLimitException(RespCode.TOO_MANY_REQUESTS, result.getRemainingTime());
		}
	}

	/**
	 * 失败次数限制检查
	 */
	private void checkFailLimit(String ip) {
		// 检查 IP 锁定
		RateLimitUtils.RateLimitResult ipResult = rateLimitUtils.checkIpLocked(ip);
		if (!ipResult.isAllowed()) {
			log.debug("IP 锁定检查失败 - IP: {}, 剩余时间: {}秒", ip, ipResult.getRemainingTime());
			throw new RateLimitException(RespCode.IP_LOCKED, ipResult.getRemainingTime());
		}

		// 账户锁定检查需要从请求体中提取用户名或手机号
		// 由于需要在 LoginFailHandler 中记录失败次数，这里暂时只做 IP 检查
	}

	/**
	 * IP限制检查
	 */
	private void checkIpLimit(String ip) {
		String key = properties.getIpLimit().getKeyPrefix() + ":" + ip;
		RateLimitUtils.RateLimitResult result = rateLimitUtils.checkIpLimit(key);
		if (!result.isAllowed()) {
			log.debug("IP 限流检查失败 - IP: {}, 剩余时间: {}秒", ip, result.getRemainingTime());
			throw new RateLimitException(RespCode.TOO_MANY_REQUESTS, result.getRemainingTime());
		}
	}

	/**
	 * 全局限流检查
	 */
	private void checkGlobalLimit() {
		RateLimitUtils.RateLimitResult result = rateLimitUtils.checkGlobalLimit();
		if (!result.isAllowed()) {
			log.debug("全局限流检查失败 - 剩余时间: {}秒", result.getRemainingTime());
			throw new RateLimitException(RespCode.TOO_MANY_REQUESTS, result.getRemainingTime());
		}
	}

	/**
	 * 获取请求ID
	 */
	private String getRequestId(HttpServletRequest request) {
		// 优先使用请求头中的 requestId
		String requestId = request.getHeader("X-Request-ID");
		if (StringUtils.hasText(requestId)) {
			return requestId;
		}
		// 使用 session ID 或生成随机ID
		return java.util.UUID.randomUUID().toString();
	}

	/**
	 * 获取客户端IP
	 */
	private String getClientIp(HttpServletRequest request) {
		String ip = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
			return ip.split(",")[0].trim();
		}
		ip = request.getHeader("X-Real-IP");
		if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
			return ip;
		}
		return request.getRemoteAddr();
	}

	/**
	 * 处理限流异常
	 */
	private void handleRateLimitException(HttpServletResponse response, RateLimitException e) throws IOException {
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setStatus(HttpServletResponse.SC_TOO_MANY_REQUESTS);

		com.arvinxy.domain.resp.Resp resp = new com.arvinxy.domain.resp.Resp(e.getRespCode().getCode(), e.getMessage());
		final PrintWriter writer = response.getWriter();
		writer.print(new Gson().toJson(resp));
		writer.flush();
		writer.close();
	}
}