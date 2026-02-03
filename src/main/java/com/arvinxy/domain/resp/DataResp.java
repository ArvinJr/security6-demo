package com.arvinxy.domain.resp;

import com.arvinxy.enums.ResultCode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serial;

/**
 * 含数据的返回体
 *
 * @author arvin
 * @date 2026/02/03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class DataResp<T> extends Resp {
	@Serial
	private static final long serialVersionUID = 7228635756502214367L;

	/**
	 * 返回信息主体
	 */
	protected T data;

	public DataResp(Integer code, String message, T data) {
		super(code, message);
		this.data = data;
	}

	public static <T> DataResp<T> fromResultCode(ResultCode resultCode, T data) {
		return new DataResp<>(resultCode.getCode(), resultCode.getMessage(), data);
	}

	public static <T> DataResp<T> ok(T data) {
		return DataResp.fromResultCode(ResultCode.OK, data);
	}

}
