package com.arvinxy.handler.resource.openapi;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author arvin
 * @date 2026/02/02
 */
@Data
public class OpenApiLoginInfo implements Serializable {

	@Serial
	private static final long serialVersionUID = -5583773037005394914L;

	private String appId;
	private String appSecret;
	private String merchantName;

}
