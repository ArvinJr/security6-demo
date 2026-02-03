package com.arvinxy.domain.resp;

import com.arvinxy.enums.ResultCode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serial;

/**
 * 分页返回体
 *
 * @author arvin
 * @date 2026/02/03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class PageResp<T> extends DataResp<T> {
	@Serial
	private static final long serialVersionUID = -4298235420232967002L;

	/**
	 * 总数据条数
	 */
	private Long total;

	public PageResp(Integer code, String message, T data, Long total) {
		super(code, message, data);
		this.total = total;
	}

	public static <T> PageResp<T> fromResultCode(ResultCode resultCode, T data, Long total) {
		return new PageResp<>(resultCode.getCode(), resultCode.getMessage(), data, total);
	}

	public static <T> PageResp<T> ok(T data, Long total) {
		return fromResultCode(ResultCode.OK, data, total);
	}
}
