package com.seamless.security.guardrail.privacy.pii.masking;

/**
 * PII数据掩码策略
 *
 * @author William Qin
 **/
public interface MaskingStrategy {

	/**
	 * 掩码
	 * @param raw 原始数据
	 * @return 掩码后的数据
	 */
	String mask(String raw);

}
