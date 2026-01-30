package com.seamless.security.guardrail.privacy.pii.masking;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.core.util.CollectionUtils;
import com.seamless.security.guardrail.core.util.StringUtils;
import com.seamless.security.guardrail.privacy.pii.masking.impl.EmailMaskingStrategy;
import com.seamless.security.guardrail.privacy.pii.masking.impl.PhoneMaskingStrategy;
import com.seamless.security.guardrail.privacy.pii.PIIType;

/**
 * PII数据脱敏接口
 *
 * @author William Qin
 **/
public class PiiMasker {

	private static final Map<PIIType, MaskingStrategy> DEFAULT_STRATEGIES = Map.of(PIIType.PHONE,
			new PhoneMaskingStrategy(), PIIType.EMAIL, new EmailMaskingStrategy());

	private final EnumMap<PIIType, MaskingStrategy> strategies;

	public PiiMasker() {
		this(new EnumMap<>(DEFAULT_STRATEGIES));
	}

	public PiiMasker(Map<PIIType, MaskingStrategy> strategies) {
		this.strategies = new EnumMap<>(Objects.requireNonNull(strategies));
	}

	/**
	 * 根据命中结果对文本进行脱敏
	 * <p>
	 * 要求： 1. hits 必须是 merge 后的结果 2. 不允许重叠区间
	 * </p>
	 * @param text 待脱敏的文本
	 * @param hits 命中结果
	 * @return 脱敏后的文本
	 */
	public String mask(String text, List<Hit> hits) {
		if (!StringUtils.hasText(text) || CollectionUtils.isEmpty(hits)) {
			return text;
		}

		StringBuilder sb = new StringBuilder(text);
		int offset = 0;

		for (Hit hit : hits) {

			PIIType type = PIIType.fromName(hit.entry().id());
			MaskingStrategy strategy = strategies.get(type);

			if (strategy == null) {
				continue;
			}

			String masked = strategy.mask(hit.getTerm());

			int start = hit.location().start() + offset;
			int end = hit.location().end() + offset;

			sb.replace(start, end, masked);

			offset += masked.length() - (end - start);
		}

		return sb.toString();
	}

}
