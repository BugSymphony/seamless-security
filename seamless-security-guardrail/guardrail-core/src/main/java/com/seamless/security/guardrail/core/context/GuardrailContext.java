package com.seamless.security.guardrail.core.context;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.api.engine.GuardrailRequest;
import com.seamless.security.guardrail.core.engine.lifecycle.EnginePhase;

/**
 * Guardrail引擎上下文
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString
public class GuardrailContext {

	private final GuardrailRequest request;

	private final Object rawInput;

	private Object input;

	private EnginePhase phase = EnginePhase.INIT;

	private Map<String, Object> attributes;

	public GuardrailContext(GuardrailRequest request) {
		this.request = request;
		this.rawInput = request.getPayload();
		this.input = request.getPayload();
	}

	public <T> T getRawInput() {
		return (T) rawInput;
	}

	public <T> T getInput() {
		return (T) input;
	}

}
