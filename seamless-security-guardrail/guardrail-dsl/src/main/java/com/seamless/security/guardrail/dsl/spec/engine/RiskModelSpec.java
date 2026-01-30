package com.seamless.security.guardrail.dsl.spec.engine;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.dsl.spec.ConfigSpec;

/**
 * 风险模型 Spec
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
public class RiskModelSpec extends ConfigSpec {

	public RiskModelSpec(String name, Map<String, Object> config) {
		super(name, config);
	}

	public RiskModelSpec() {
	}

}
