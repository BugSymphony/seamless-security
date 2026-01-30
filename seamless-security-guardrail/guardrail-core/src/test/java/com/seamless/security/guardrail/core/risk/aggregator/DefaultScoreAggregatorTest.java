package com.seamless.security.guardrail.core.risk.aggregator;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.seamless.security.guardrail.api.detector.DetectorResult;
import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.core.risk.model.RiskModel;
import com.seamless.security.guardrail.core.risk.model.impl.WeightedSigmoidRiskModel;
import com.seamless.security.guardrail.core.risk.scorer.DetectorScore;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
class DefaultScoreAggregatorTest {

	@Test
	void aggregate_shouldReturnSafe_whenInputIsEmpty() {
		RiskModel riskModel = new WeightedSigmoidRiskModel(5.0, 0.5, 10.0);
		DefaultScoreAggregator aggregator = new DefaultScoreAggregator(riskModel);

		AggregateScore score = aggregator.aggregate(List.of());

		assertTrue(score.isSafe());
	}

	@Test
	void aggregate_shouldTriggerRedLine_whenCriticalExists() {
		RiskModel riskModel = new WeightedSigmoidRiskModel(5.0, 0.5, 10.0);
		DefaultScoreAggregator aggregator = new DefaultScoreAggregator(riskModel);

		DetectorScore critical = detectorScore("detector-A", 0.9, Severity.CRITICAL);
		DetectorScore normal = detectorScore("detector-B", 0.2, Severity.LOW);

		AggregateScore score = aggregator.aggregate(List.of(critical, normal));

		assertTrue(score.redLine());
		assertEquals(Severity.CRITICAL, score.highestSeverity());
	}

	@Test
	void aggregate_shouldAggregateScoresWithWeights() {
		RiskModel riskModel = new WeightedSigmoidRiskModel(5.0, 0.5, 10.0);

		DefaultScoreAggregator aggregator = new DefaultScoreAggregator(riskModel, Map.of("detector-A", 2.0));

		DetectorScore a = detectorScore("detector-A", 0.4, Severity.MEDIUM);
		DetectorScore b = detectorScore("detector-B", 0.2, Severity.LOW);

		AggregateScore score = aggregator.aggregate(List.of(a, b));

		assertFalse(score.isSafe());
		assertFalse(score.redLine());

		assertTrue(score.score() > 0.0);
		assertTrue(score.score() < 1.0);

		assertEquals(Severity.MEDIUM, score.highestSeverity());
	}

	private static DetectorScore detectorScore(String detectorId, double score, Severity severity) {
		return DetectorScore.of(score, severity, DetectorResult.builder().detectorId(detectorId).build());
	}

}