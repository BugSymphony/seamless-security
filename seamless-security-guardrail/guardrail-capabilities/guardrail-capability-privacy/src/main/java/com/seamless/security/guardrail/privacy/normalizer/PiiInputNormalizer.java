package com.seamless.security.guardrail.privacy.normalizer;

import java.util.List;

import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.api.detector.DetectorResult;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.pipeline.InputNormalizer;
import com.seamless.security.guardrail.core.detector.DefaultDetectorContext;
import com.seamless.security.guardrail.core.util.CollectionUtils;
import com.seamless.security.guardrail.privacy.detector.PiiRegexDetector;
import com.seamless.security.guardrail.privacy.pii.masking.PiiMasker;

/**
 * PII数据输入数据预处理
 *
 * @author William Qin
 **/
public class PiiInputNormalizer implements InputNormalizer {

	private final PiiRegexDetector detector;

	private final PiiMasker masker;

	public PiiInputNormalizer(PiiRegexDetector detector, PiiMasker masker) {
		this.detector = detector;
		this.masker = masker;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> T normalize(T input) {

		if (!(input instanceof String text)) {
			return input;
		}

		return (T) normalizeText(text);
	}

	private String normalizeText(String text) {

		DetectorContext context = new DefaultDetectorContext(text);
		DetectorResult result = detector.detect(context);
		List<Hit> hits = result.hits();

		return CollectionUtils.isEmpty(hits) ? text : masker.mask(text, hits);
	}

}
