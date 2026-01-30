package com.seamless.security.guardrail.core.detector;

import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.core.util.CollectionUtils;

/**
 * Detector 执行上下文
 *
 * @author William Qin
 **/
public class DefaultDetectorContext implements DetectorContext {

	private final Object rawPayload;

	private Object payload;

	private final Map<String, Object> attributes = new HashMap<>();

	public DefaultDetectorContext(Object payload) {
		this.rawPayload = payload;
		this.payload = payload;
	}

	@Override
	public <T> T getPayload() {
		return (T) payload;
	}

	@Override
	public <T> T getRawPayload() {
		return (T) rawPayload;
	}

	@Override
	public void mutatePayload(UnaryOperator transformer) {
		this.payload = transformer.apply(this.payload);
	}

	@Override
	public Map<String, Object> getAttributes() {
		return attributes;
	}

	public void setAttributes(Map<String, Object> attributes) {
		if (CollectionUtils.isEmpty(attributes)) {
			return;
		}
		this.attributes.putAll(attributes);
	}

	public void setAttribute(String key, Object value) {
		attributes.put(key, value);
	}

}
