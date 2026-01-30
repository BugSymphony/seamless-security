package com.seamless.security.guardrail.dsl.spec.pipeline;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.dsl.spec.ConfigSpec;

/**
 * 决策转换器规范对象
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
public class DecisionTransformerSpec extends ConfigSpec {

	private String type;

	public DecisionTransformerSpec(String name, String type, Map<String, Object> config) {
		super(name, config);
		this.type = type;
	}

	public DecisionTransformerSpec() {
	}

}
