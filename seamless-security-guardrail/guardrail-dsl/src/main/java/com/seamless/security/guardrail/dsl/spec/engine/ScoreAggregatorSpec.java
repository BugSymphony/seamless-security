package com.seamless.security.guardrail.dsl.spec.engine;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.dsl.spec.ConfigSpec;

/**
 * 评分聚合器配置
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
public class ScoreAggregatorSpec extends ConfigSpec {

	/**
	 * 风险模型
	 */
	private RiskModelSpec riskModel = new RiskModelSpec("decreasingCumulative",
			Map.of("decayFactor", 0.75, "maxRaw", 10));

	/**
	 * 检测器权重表（detectorId -> weight）
	 */
	private Map<String, Double> detectorWeights;

	public ScoreAggregatorSpec(String name, RiskModelSpec riskModel, Map<String, Double> detectorWeight,
			Map<String, Object> config) {
		super(name, config);
		this.riskModel = riskModel;
		this.detectorWeights = detectorWeights;
	}

	public ScoreAggregatorSpec() {
	}

}
