package com.arvinxy.security.handler.login;

import com.arvinxy.domain.resp.DataResp;
import com.arvinxy.domain.resp.Resp;
import com.arvinxy.enums.RespCode;
import com.arvinxy.properties.SecurityProperties;
import com.arvinxy.security.domain.UserLoginInfo;
import com.arvinxy.security.domain.vo.LoginSucceedVo;
import com.arvinxy.utils.EntityUtils;
import com.arvinxy.utils.JwtUtils;
import com.arvinxy.utils.RateLimitUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import io.github.arvinjr.leaf.IDGen;
import io.github.arvinjr.leaf.common.Result;
import io.github.arvinjr.leaf.common.Status;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * 登录成功处理器
 *
 * @author arvin
 * @date 2026/02/01
 */
@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

	private final JwtUtils jwtUtils;
	private final SecurityProperties securityProperties;
	private final IDGen idGen;
	private final ObjectMapper objectMapper;
	private final RateLimitUtils rateLimitUtils;

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
		Resp resp;

		final Object principal = authentication.getPrincipal();
		if (principal == null || !(principal instanceof UserLoginInfo)) {
			// 登录处理器出现问题时的处理
			resp = RespCode.INTERNAL_SERVER_ERROR.toResp();
		} else {
			// 登录成功
			final UserLoginInfo currentUser = (UserLoginInfo) principal;

			// 清除失败计数
			clearLoginFailure(request, currentUser);

			final Result idResult = idGen.get();
			if (idResult.getStatus().equals(Status.EXCEPTION)) {
				resp = RespCode.INTERNAL_SERVER_ERROR.toResp();
			} else {
				currentUser.setSessionId(idResult.getId());

				final LoginSucceedVo vo = LoginSucceedVo.builder()
						.token(generateToken(currentUser))
						.refreshToken(generateRefreshToken(currentUser))
						.build();

				// 第三方登录专用
				final Object details = authentication.getDetails();
				if (details instanceof String) {
					vo.setNickName((String) details);
				}

				// TODO redis 记录用户态

				resp = DataResp.ok(vo);
			}
		}

		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);

		final PrintWriter writer = response.getWriter();
		writer.print(new Gson().toJson(resp));
		writer.flush();
		writer.close();
	}

	private String generateToken(UserLoginInfo currentUser) {
		final long expiredTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(securityProperties.getTokenExpireMinutes());
		return jwtUtils.createJwt(currentUser.getUserId().toString(),
				EntityUtils.convertEntity2Map(currentUser),
				expiredTime);
	}

	private String generateRefreshToken(UserLoginInfo currentUser) {
		final long expiredTime = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(securityProperties.getRefreshTokenExpireDays());
		return jwtUtils.createJwt(currentUser.getUserId().toString(),
				EntityUtils.convertEntity2Map(currentUser),
				expiredTime);
	}

	/**
	 * 清除登录失败记录
	 */
	private void clearLoginFailure(HttpServletRequest request, UserLoginInfo currentUser) {
		String account = currentUser.getUsername();
		String ip = getClientIp(request);
		rateLimitUtils.clearLoginFailure(account, ip);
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
