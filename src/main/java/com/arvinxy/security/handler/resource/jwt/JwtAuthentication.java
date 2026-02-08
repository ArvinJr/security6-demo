package com.arvinxy.security.handler.resource.jwt;

import com.arvinxy.security.domain.UserLoginInfo;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.io.Serial;

/**
 * spring security 登录认证的数据载体，作用相当于dto
 * jwt 解析用
 *
 * @author arvin
 * @date 2026/02/01
 */
@Getter
@Setter
public class JwtAuthentication extends AbstractAuthenticationToken {

	@Serial
	private static final long serialVersionUID = -7819173376982144050L;

	private String jwtToken;

	private UserLoginInfo currentUser;

	public JwtAuthentication() {
		// 不需要权限
		super(null);
	}

	@Override
	public Object getCredentials() {
		return isAuthenticated() ? null : jwtToken;
	}

	@Override
	public Object getPrincipal() {
		return isAuthenticated() ? currentUser : jwtToken;
	}
}
