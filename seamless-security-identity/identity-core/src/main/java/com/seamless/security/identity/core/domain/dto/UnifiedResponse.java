package com.seamless.security.identity.core.domain.dto;

import java.io.Serial;
import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应
 *
 * @author William Qin
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnifiedResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 4464741663782354561L;

	/**
	 * 结果。0: 失败, 1: 成功
	 */
	private int result;

	/**
	 * 消息
	 */
	private String message;

	/**
	 * 数据
	 */
	private Object data;

	public static UnifiedResponse success(Object data) {
		return new UnifiedResponse(1, "成功", data);
	}

	public static UnifiedResponse fail(UnifiedErrorObject errorObject) {
		return new UnifiedResponse(0, errorObject.getMessage(), errorObject);
	}

}
