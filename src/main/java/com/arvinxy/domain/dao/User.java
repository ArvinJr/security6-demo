package com.arvinxy.domain.dao;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Data
@Builder
// @NoArgsConstructor
public class User implements Serializable {

	@Serial
	private static final long serialVersionUID = -5148896881363254032L;

	private Long userId;
	private String username;
	private String password;
	private String roleId;
	private String phone;

}
