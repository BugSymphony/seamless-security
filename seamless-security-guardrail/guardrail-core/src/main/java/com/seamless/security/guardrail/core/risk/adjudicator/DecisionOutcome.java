package com.seamless.security.guardrail.core.risk.adjudicator;

import com.seamless.security.guardrail.api.model.DecisionType;
import com.seamless.security.guardrail.core.risk.aggregator.AggregateScore;

/**
 * 决策结果
 *
 * @author William Qin
 **/
public record DecisionOutcome(

		/**
		 * 决策类型
		 */
		DecisionType decisionType,

		/**
		 * 综合评分
		 */
		AggregateScore score

) {

	public static DecisionOutcome allow() {
		return new DecisionOutcome(DecisionType.ALLOW, null);
	}

	public static DecisionOutcome of(DecisionType type, AggregateScore score) {
		return new DecisionOutcome(type, score);
	}

}
