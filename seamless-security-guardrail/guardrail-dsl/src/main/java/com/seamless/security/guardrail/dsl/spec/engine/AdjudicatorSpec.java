package com.seamless.security.guardrail.dsl.spec.engine;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.api.model.DecisionType;
import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.core.risk.adjudicator.AdjudicationPolicy;

/**
 * 仲裁器配置
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdjudicatorSpec {

	/**
	 * 是否启用红线
	 */
	private boolean redLineEnabled = true;

	/**
	 * 红线触发时的决策
	 */
	private DecisionType redLineDecision = DecisionType.BLOCK;

	/**
	 * 严重度兜底策略 (可选，按需配置)
	 */
	private Map<Severity, DecisionType> severityDecisions = new EnumMap<>(Severity.class);

	/**
	 * 默认决策
	 */
	private DecisionType defaultDecision = DecisionType.ALLOW;

	/**
	 * 分数阈值策略（按优先级从高到低）
	 */
	private List<ScoreRuleSpec> rule = List.of(new ScoreRuleSpec(0.75, DecisionType.BLOCK),
			new ScoreRuleSpec(0.45, DecisionType.REVIEW), new ScoreRuleSpec(0.25, DecisionType.DEGRADE));

	public List<AdjudicationPolicy.ScoreRule> toScoreRules() {
		return rule == null ? null
				: rule.stream().map(r -> new AdjudicationPolicy.ScoreRule(r.getMinScore(), r.getDecision())).toList();
	}

	@AllArgsConstructor
	@NoArgsConstructor
	@Getter
	@Setter
	@ToString
	public static class ScoreRuleSpec {

		/**
		 * 分数下限（包含）
		 */
		private double minScore;

		/**
		 * 命中该规则时的决策
		 */
		private DecisionType decision;

	}

}
