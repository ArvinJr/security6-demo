package com.arvinxy.security.handler.login.oauth2.gitee;

import com.arvinxy.security.domain.UserLoginInfo;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.io.Serial;

/**
 * spring security 登录认证的数据载体，作用相当于dto
 * gitee 登录用
 *
 * @author arvin
 * @date 2026/02/01
 */
@Getter
@Setter
public class GiteeAuthentication extends AbstractAuthenticationToken {

	@Serial
	private static final long serialVersionUID = 5999130097983208036L;

	private String code;

	private UserLoginInfo currentUser;

	public GiteeAuthentication() {
		// 不需要权限
		super(null);
	}

	@Override
	public Object getCredentials() {
		return isAuthenticated() ? null : code;
	}

	@Override
	public Object getPrincipal() {
		return isAuthenticated() ? currentUser : null;
	}
}
