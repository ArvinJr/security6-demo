package com.arvinxy.domain.resp;

import com.arvinxy.enums.RespCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 返回体的总父类
 *
 * @author arvin
 * @date 2026/02/03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Resp implements Serializable {

	@Serial
	private static final long serialVersionUID = 8117953331952991206L;

	/**
	 * 接口状态码
	 */
	protected Integer code;

	/**
	 * 信息描述
	 */
	protected String message;

	public static Resp fromResultCode(RespCode respCode) {
		return new Resp(respCode.getCode(), respCode.getMessage());
	}

}
