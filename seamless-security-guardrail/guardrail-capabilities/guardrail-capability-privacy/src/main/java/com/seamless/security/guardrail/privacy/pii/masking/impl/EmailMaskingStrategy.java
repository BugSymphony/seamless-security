package com.seamless.security.guardrail.privacy.pii.masking.impl;

import com.seamless.security.guardrail.privacy.pii.masking.MaskingStrategy;

/**
 * 邮箱掩码策略
 *
 * @author William Qin
 **/
public class EmailMaskingStrategy implements MaskingStrategy {

	@Override
	public String mask(String raw) {
		int idx = raw.indexOf('@');
		return "***@" + raw.substring(idx + 1);
	}

}
