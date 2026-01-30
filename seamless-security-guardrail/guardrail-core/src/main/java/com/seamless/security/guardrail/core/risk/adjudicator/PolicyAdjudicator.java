package com.seamless.security.guardrail.core.risk.adjudicator;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.seamless.security.guardrail.api.model.DecisionType;
import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.core.risk.aggregator.AggregateScore;
import com.seamless.security.guardrail.core.util.Assert;

/**
 * 风险仲裁器
 *
 * @author William Qin
 **/
public class PolicyAdjudicator implements Adjudicator {

	private final AdjudicationPolicy policy;

	private final List<AdjudicationPolicy.ScoreRule> scoreRules;

	public PolicyAdjudicator(AdjudicationPolicy policy) {
		this.policy = Objects.requireNonNull(policy, "policy must not be null");
		Assert.notEmpty(policy.getScoreRules(), "policy scoreRules cannot be empty");
		this.scoreRules = policy.getScoreRules().stream().sorted().collect(Collectors.toList());
	}

	@Override
	public DecisionOutcome adjudicate(AggregateScore aggregateScore) {

		if (aggregateScore == null || aggregateScore.isSafe()) {
			return DecisionOutcome.of(DecisionType.ALLOW, aggregateScore);
		}

		// 1. 红线优先（最高优先级）
		if (policy.isRedLineEnabled() && aggregateScore.redLine()) {
			return DecisionOutcome.of(policy.getRedLineDecision(), aggregateScore);
		}

		// 2. 严重度兜底
		Severity severity = aggregateScore.highestSeverity();
		if (severity != null) {
			DecisionType decision = policy.getSeverityDecisions().get(severity);
			if (decision != null) {
				return DecisionOutcome.of(decision, aggregateScore);
			}
		}

		// 3. 分数阈值判决（从高到低）
		double score = aggregateScore.score();
		for (AdjudicationPolicy.ScoreRule rule : scoreRules) {
			if (score >= rule.getMinScore()) {
				return DecisionOutcome.of(rule.getDecision(), aggregateScore);
			}
		}

		// 4. 默认放行
		return DecisionOutcome.of(policy.getDefaultDecision(), aggregateScore);
	}

}