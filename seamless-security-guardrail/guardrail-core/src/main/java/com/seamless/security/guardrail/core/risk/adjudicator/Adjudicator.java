package com.seamless.security.guardrail.core.risk.adjudicator;

import com.seamless.security.guardrail.core.risk.aggregator.AggregateScore;

/**
 * 仲裁器
 *
 * @author William Qin
 **/
public interface Adjudicator {

	/**
	 * 评估结果
	 * @param aggregateScore 评分聚合结果
	 * @return 决策结果
	 */
	DecisionOutcome adjudicate(AggregateScore aggregateScore);

}
