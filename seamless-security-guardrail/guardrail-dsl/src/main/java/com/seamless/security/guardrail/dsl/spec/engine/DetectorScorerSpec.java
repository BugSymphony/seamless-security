package com.seamless.security.guardrail.dsl.spec.engine;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.dsl.spec.ConfigSpec;

/**
 * 检测评分器配置
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
public class DetectorScorerSpec extends ConfigSpec {

	/**
	 * 风险模型
	 */
	private RiskModelSpec riskModel = new RiskModelSpec("weightedSigmoid",
			Map.of("k", 1.2, "theta", 4d, "maxRaw", 12d));

	public DetectorScorerSpec(String name, RiskModelSpec riskModel, Map<String, Object> config) {
		super(name, config);
		this.riskModel = riskModel;
	}

	public DetectorScorerSpec() {
	}

}
