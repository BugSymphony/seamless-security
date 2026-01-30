package com.seamless.security.guardrail.dsl.spec.pipeline;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.dsl.spec.ConfigSpec;

/**
 * 输入规范化 Spec 规范对象
 *
 * @author William Qin
 **/

@Getter
@Setter
@ToString(callSuper = true)
public class InputNormalizerSpec extends ConfigSpec {

	private String type;

	public InputNormalizerSpec(String name, String type, Map<String, Object> config) {
		super(name, config);
		this.type = type;
	}

	public InputNormalizerSpec() {
	}

}
