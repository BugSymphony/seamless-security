package com.seamless.security.guardrail.core.detector;

import java.util.HashMap;
import java.util.Map;

import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.core.context.GuardrailContext;
import com.seamless.security.guardrail.core.util.CollectionUtils;

/**
 * Detector 执行上下文构建器
 *
 * @author William Qin
 **/
public class DetectorContextBuilder {

	private Object payload;

	private Map<String, Object> attributes = new HashMap<>();

	public static DetectorContextBuilder of() {
		return new DetectorContextBuilder();
	}

	public DetectorContextBuilder payload(Object payload) {
		this.payload = payload;
		return this;
	}

	public DetectorContextBuilder attributes(Map<String, Object> attributes) {
		if (CollectionUtils.isEmpty(attributes)) {
			return this;
		}
		this.attributes.putAll(attributes);
		return this;
	}

	public DetectorContextBuilder attribute(String key, Object value) {
		this.attributes.put(key, value);
		return this;
	}

	public DetectorContextBuilder guardrailContext(GuardrailContext guardrailContext) {
		this.payload = guardrailContext.getInput();
		this.attributes = guardrailContext.getAttributes();
		return this;
	}

	public DetectorContext build() {
		DefaultDetectorContext detectorContext = new DefaultDetectorContext(payload);
		if (!CollectionUtils.isEmpty(attributes)) {
			detectorContext.setAttributes(attributes);
		}
		return detectorContext;
	}

}
