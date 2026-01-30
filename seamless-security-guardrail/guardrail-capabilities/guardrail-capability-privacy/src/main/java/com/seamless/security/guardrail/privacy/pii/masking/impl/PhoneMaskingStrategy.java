package com.seamless.security.guardrail.privacy.pii.masking.impl;

import com.seamless.security.guardrail.privacy.pii.masking.MaskingStrategy;

/**
 * 手机号码掩码策略
 *
 * @author William Qin
 **/
public class PhoneMaskingStrategy implements MaskingStrategy {

	@Override
	public String mask(String raw) {
		return raw.replaceAll("(\\d{3})\\d{4}(\\d+)", "$1****$2");
	}

}