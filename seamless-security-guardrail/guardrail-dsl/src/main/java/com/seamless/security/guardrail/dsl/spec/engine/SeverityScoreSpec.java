package com.seamless.security.guardrail.dsl.spec.engine;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.api.model.Severity;

/**
 * 严重度评分配置
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SeverityScoreSpec {

	private double safe = 0.0;

	private double low = 1.5;

	private double medium = 4.0;

	private double high = 6.0;

	private double critical = 10.0;

	/**
	 * 转换为 Map
	 * @return Map
	 */
	public Map<Severity, Double> toMap() {
		return Map.of(Severity.SAFE, safe, Severity.LOW, low, Severity.MEDIUM, medium, Severity.HIGH, high,
				Severity.CRITICAL, critical);
	}

}
