package com.arvinxy.security.handler.login.sms;

import com.arvinxy.security.domain.UserLoginInfo;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.io.Serial;

/**
 * spring security 登录认证的数据载体，作用相当于dto
 * 短信登录用
 *
 * @author arvin
 * @date 2026/02/01
 */
@Getter
@Setter
public class SmsAuthentication extends AbstractAuthenticationToken {

	@Serial
	private static final long serialVersionUID = 8925818360476913779L;

	private String phone;
	private String captcha;

	private UserLoginInfo currentUser;

	public SmsAuthentication() {
		// 不需要权限
		super(null);
	}

	@Override
	public Object getCredentials() {
		return isAuthenticated() ? null : captcha;
	}

	@Override
	public Object getPrincipal() {
		return isAuthenticated() ? currentUser : phone;
	}
}
