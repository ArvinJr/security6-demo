package com.arvinxy.security.domain.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 登录成功的返回体
 *
 * @author arvin
 * @date 2026/02/05
 */
@Data
@Builder
public class LoginSucceedVo implements Serializable {

	@Serial
	private static final long serialVersionUID = 4710740263610802447L;

	private String token;

	private String refreshToken;

	/**
	 * 仅初次通过第三方登录成功后的返回
	 * 还需完善系统用户信息
	 */
	private String nickName;

}
