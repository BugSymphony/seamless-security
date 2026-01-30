package com.seamless.security.guardrail.api.pipeline;

/**
 * 输入标准化 / 预处理
 *
 * @author William Qin
 **/
public interface InputNormalizer {

	/**
	 * 对输入进行标准化 / 预处理
	 * @param input 输入
	 * @param <T> 输入类型
	 * @return 处理后的输入
	 */
	<T> T normalize(T input);

}
