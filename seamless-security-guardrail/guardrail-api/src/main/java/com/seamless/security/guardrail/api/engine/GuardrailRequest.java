package com.seamless.security.guardrail.api.engine;

import java.util.Map;

import lombok.Builder;

/**
 * 安全评估请求
 *
 * @author William Qin
 **/
@Builder // 以防未来扩展，使用Builder
public record GuardrailRequest(

		/**
		 * 负载
		 * <p>
		 * 待检测的数据，支持多种类型数据类型
		 * </p>
		 */
		Object payload,

		/**
		 * 属性
		 */
		Map<String, Object> attributes) {

	/**
	 * 获取负载
	 * @param <T> 负载类型
	 * @return 负载
	 */
	public <T> T getPayload() {
		return (T) payload;
	}

	public static GuardrailRequest of(Object payload) {
		return GuardrailRequest.builder().payload(payload).build();
	}

}
