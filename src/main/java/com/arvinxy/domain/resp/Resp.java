package com.arvinxy.domain.resp;

import com.arvinxy.enums.ResultCode;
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

	public static Resp fromResultCode(ResultCode resultCode) {
		return new Resp(resultCode.getCode(), resultCode.getMessage());
	}

	public static Resp ok() {
		return Resp.fromResultCode(ResultCode.OK);
	}

	public static Resp created() {
		return Resp.fromResultCode(ResultCode.CREATED);
	}

	public static Resp updated() {
		return Resp.fromResultCode(ResultCode.UPDATED);
	}

	public static Resp deleted() {
		return Resp.fromResultCode(ResultCode.DELETED);
	}

	public static Resp badRequest() {
		return Resp.fromResultCode(ResultCode.BAD_REQUEST);
	}

	public static Resp unauthorized() {
		return Resp.fromResultCode(ResultCode.UNAUTHORIZED);
	}

	public static Resp forbidden() {
		return Resp.fromResultCode(ResultCode.FORBIDDEN);
	}

	public static Resp notFound() {
		return Resp.fromResultCode(ResultCode.NOT_FOUND);
	}

	public static Resp internalServerError() {
		return Resp.fromResultCode(ResultCode.INTERNAL_SERVER_ERROR);
	}

	public static Resp repeatSubmit() {
		return Resp.fromResultCode(ResultCode.REPEAT_SUBMIT);
	}

}
