package com.seamless.security.identity.core.domain.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 统一错误对象
 *
 * @author William Qin
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UnifiedErrorObject implements Serializable {

	private static final long serialVersionUID = -3063032095788030104L;

	/**
	 * 状态码
	 */
	@Builder.Default
	private int status = HttpStatus.INTERNAL_SERVER_ERROR.value();

	/**
	 * 错误码
	 */
	private String error;

	/**
	 * 错误信息
	 */
	private String message;

}
