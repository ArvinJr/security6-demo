package com.arvinxy.handler.login;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author arvin
 * @date 2026/02/01
 * <p>
 * 将在用户登录成功后放到jwt payload中的参数
 */
@Data
public class UserLoginInfo implements Serializable {

	@Serial
	private static final long serialVersionUID = 4420957595320124768L;

	private String sessionId;
	private Long userId;
	private String nickName;
	private String roleId;

	private Long expiredTime;
}
