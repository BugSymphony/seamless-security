package com.seamless.security.guardrail.core.risk.severity;

import java.util.EnumMap;
import java.util.Map;

import com.seamless.security.guardrail.api.model.Severity;

/**
 * 默认的违规等级评分提供者
 *
 * @author William Qin
 **/
public class DefaultSeverityScoreProvider implements SeverityScoreProvider {

	private final Map<Severity, Double> scores;

	public DefaultSeverityScoreProvider() {
		this.scores = new EnumMap<>(Severity.class);
		this.scores.putAll(defaultScores());
	}

	public DefaultSeverityScoreProvider(Map<Severity, Double> customScores) {
		this.scores = new EnumMap<>(Severity.class);
		this.scores.putAll(defaultScores());
		if (customScores != null && !customScores.isEmpty()) {
			this.scores.putAll(customScores);
		}
	}

	@Override
	public double scoreOf(Severity severity) {
		return scores.getOrDefault(severity, 0.0);
	}

	/**
	 * 默认分数定义
	 */
	private static Map<Severity, Double> defaultScores() {
		return Map.of(Severity.SAFE, 0.0, Severity.LOW, 1.5, Severity.MEDIUM, 4.0, Severity.HIGH, 6.0,
				Severity.CRITICAL, 10.0);
	}

}
