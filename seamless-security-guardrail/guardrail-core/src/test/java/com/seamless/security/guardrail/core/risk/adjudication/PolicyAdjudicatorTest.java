package com.seamless.security.guardrail.core.risk.adjudication;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import com.seamless.security.guardrail.api.model.DecisionType;
import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.core.risk.adjudicator.AdjudicationPolicy;
import com.seamless.security.guardrail.core.risk.adjudicator.DecisionOutcome;
import com.seamless.security.guardrail.core.risk.adjudicator.PolicyAdjudicator;
import com.seamless.security.guardrail.core.risk.aggregator.AggregateScore;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author William Qin
 **/
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PolicyAdjudicatorTest {

	private PolicyAdjudicator adjudicator;

	@BeforeAll
	void setUp() {
		AdjudicationPolicy policy = new AdjudicationPolicy();
		policy.setRedLineEnabled(true);
		policy.setRedLineDecision(DecisionType.BLOCK);
		policy.setDefaultDecision(DecisionType.ALLOW);

		// 仅兜底策略使用，正式场景应该不会怎么配置
		policy.setSeverityDecisions(Map.of(Severity.CRITICAL, DecisionType.BLOCK, Severity.HIGH, DecisionType.BLOCK,
				Severity.MEDIUM, DecisionType.REVIEW));

		policy.setScoreRules(List.of(new AdjudicationPolicy.ScoreRule(0.75, DecisionType.BLOCK),
				new AdjudicationPolicy.ScoreRule(0.45, DecisionType.REVIEW),
				new AdjudicationPolicy.ScoreRule(0.25, DecisionType.DEGRADE)));

		this.adjudicator = new PolicyAdjudicator(policy);
	}

	@Test
	void shouldAllow_whenAggregateScoreIsNull() {
		DecisionOutcome outcome = adjudicator.adjudicate(null);

		assertEquals(DecisionType.ALLOW, outcome.decisionType());
	}

	@Test
	void shouldBlock_whenRedLineTriggered() {
		AggregateScore score = aggregateScore(0.1, Severity.LOW, true);

		DecisionOutcome outcome = adjudicator.adjudicate(score);

		assertEquals(DecisionType.BLOCK, outcome.decisionType());
	}

	@Test
	void shouldSeverityDecision_beforeScore() {
		// 分数很低，但 severity = MEDIUM
		AggregateScore score = aggregateScore(0.1, Severity.MEDIUM, false);

		DecisionOutcome outcome = adjudicator.adjudicate(score);

		assertEquals(DecisionType.REVIEW, outcome.decisionType());
	}

	@Test
	void shouldMatchScoreRule_whenNoSeverityOverride() {
		AggregateScore score = aggregateScore(0.5, Severity.LOW, false);

		DecisionOutcome outcome = adjudicator.adjudicate(score);

		assertEquals(DecisionType.REVIEW, outcome.decisionType());
	}

	@Test
	void shouldDefaultDecision_whenNoRuleMatched() {
		AggregateScore score = aggregateScore(0.1, Severity.LOW, false);

		DecisionOutcome outcome = adjudicator.adjudicate(score);

		assertEquals(DecisionType.ALLOW, outcome.decisionType());
	}

	private static AggregateScore aggregateScore(double score, Severity severity, boolean redLine) {
		return AggregateScore.builder().score(score).highestSeverity(severity).redLine(redLine).build();
	}

}
