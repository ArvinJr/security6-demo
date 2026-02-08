package com.arvinxy.security.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 将在用户登录成功后放到jwt payload中的参数
 *
 * @author arvin
 * @date 2026/02/01
 */
@Data
public class UserLoginInfo implements Serializable {

	@Serial
	private static final long serialVersionUID = 4420957595320124768L;

	private Long sessionId;

	private Long userId;
}
