package com.seamless.security.guardrail.core.risk.adjudicator;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.api.model.DecisionType;
import com.seamless.security.guardrail.api.model.Severity;

/**
 * 风险判定策略
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString
public class AdjudicationPolicy {

	/**
	 * 是否启用红线
	 */
	private boolean redLineEnabled = true;

	/**
	 * 红线触发时的决策
	 */
	private DecisionType redLineDecision = DecisionType.BLOCK;

	/**
	 * 严重度兜底策略 (非强制，按需配置)
	 */
	private Map<Severity, DecisionType> severityDecisions = new EnumMap<>(Severity.class);

	/**
	 * 分数阈值策略（按优先级从高到低）
	 */
	private List<ScoreRule> scoreRules = new ArrayList<>();

	/**
	 * 默认决策
	 */
	private DecisionType defaultDecision = DecisionType.ALLOW;

	@Getter
	@AllArgsConstructor
	public static class ScoreRule implements Comparable<ScoreRule> {

		/**
		 * 分数下限（包含）
		 */
		private double minScore;

		/**
		 * 命中该规则时的决策
		 */
		private DecisionType decision;

		@Override
		public int compareTo(AdjudicationPolicy.ScoreRule o) {
			return Double.compare(o.minScore, minScore);
		}

	}

}
