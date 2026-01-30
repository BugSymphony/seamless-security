package com.seamless.security.guardrail.core.risk.scorer;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.seamless.security.guardrail.api.detector.DetectorResult;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.core.risk.model.RiskModel;
import com.seamless.security.guardrail.core.risk.model.impl.WeightedSigmoidRiskModel;
import com.seamless.security.guardrail.core.risk.severity.DefaultSeverityScoreProvider;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
public class DefaultDetectorScorerTest {

	private DefaultDetectorScorer scorer;

	@BeforeEach
	void setup() {
		RiskModel riskModel = new WeightedSigmoidRiskModel(5.0, 0.5, 10.0);
		scorer = new DefaultDetectorScorer(riskModel, new DefaultSeverityScoreProvider());
	}

	@Test
	void score_shouldReturnSafe_whenResultIsNull() {
		DetectorScore score = scorer.score(null);
		assertTrue(score.isSafe());
	}

	@Test
	void score_shouldReturnSafe_whenNoHits() {
		DetectorResult result = DetectorResult.builder()
			.detectorId("test-detector")
			.length(100)
			.hits(List.of())
			.build();

		DetectorScore score = scorer.score(result);
		assertTrue(score.isSafe());
	}

	@Test
	void score_shouldProduceValidScore_andMaxSeverity() {
		// 构造命中词条
		ProhibitedEntry low = ProhibitedEntry.builder().content("test-low").severity(Severity.LOW).build();
		ProhibitedEntry high = ProhibitedEntry.builder().content("test-high").severity(Severity.HIGH).build();

		Hit hit1 = Hit.of("test-low", new Hit.Location(0, 4), low, 1.0);
		Hit hit2 = Hit.of("test-high", new Hit.Location(10, 20), high, 0.8);

		DetectorResult result = DetectorResult.builder().length(100).hits(List.of(hit1, hit2)).build();

		DetectorScore score = scorer.score(result);

		assertNotNull(score);
		assertFalse(score.isSafe());

		// Sigmoid 输出范围验证
		assertTrue(score.score() > 0.0 && score.score() < 1.0);

		// 最大严重度验证
		assertEquals(Severity.HIGH, score.severity());
	}

}
