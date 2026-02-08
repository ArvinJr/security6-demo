package com.arvinxy.security.handler.login.username;

import com.arvinxy.security.domain.UserLoginInfo;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.io.Serial;

/**
 * spring security 登录认证的数据载体，作用相当于dto
 * 用户名密码登录用
 *
 * @author arvin
 * @date 2026/02/01
 */
@Getter
@Setter
public class UsernameAuthentication extends AbstractAuthenticationToken {

	@Serial
	private static final long serialVersionUID = -6797609552883674499L;

	private String username;
	private String password;

	private UserLoginInfo currentUser;

	public UsernameAuthentication() {
		// 不需要权限
		super(null);
	}

	@Override
	public Object getCredentials() {
		return isAuthenticated() ? null : password;
	}

	@Override
	public Object getPrincipal() {
		return isAuthenticated() ? currentUser : username;
	}
}
