package com.arvinxy.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author arvin
 * @date 2026/02/01
 */
@Data
public class UsernameDto implements Serializable {
	@Serial
	private static final long serialVersionUID = 2374276992701434342L;

	private String username;
	private String password;

}
