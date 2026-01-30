package com.seamless.security.guardrail.core.risk.model;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.seamless.security.guardrail.core.risk.model.impl.WeightedSigmoidRiskModel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author William Qin
 **/
public class WeightedSigmoidRiskModelTest {

	@Test
	void contribution_shouldMultiplyAllFactors() {
		RiskModel model = new WeightedSigmoidRiskModel(1.0, 0.0, 100);

		ScoreSignal signal = new ScoreSignal(2.0, 3.0, 0.5);

		assertEquals(3.0, model.contribution(signal));
	}

	@Test
	void aggregate_shouldSumSignals() {
		RiskModel model = new WeightedSigmoidRiskModel(1.0, 0.0, 100);

		List<ScoreSignal> signals = List.of(new ScoreSignal(1.0, 2.0, 1.0), new ScoreSignal(2.0, 1.0, 0.5));

		assertEquals(3.0, model.aggregate(signals));
	}

	@Test
	void aggregate_shouldCapAtMaxRawScore() {
		RiskModel model = new WeightedSigmoidRiskModel(1.0, 0.0, 5.0);

		List<ScoreSignal> signals = List.of(new ScoreSignal(3.0, 2.0, 1.0), new ScoreSignal(1.0, 1.0, 1.0));

		assertEquals(5.0, model.aggregate(signals));
	}

	@Test
	void compress_shouldProduceValueBetweenZeroAndOne() {
		RiskModel model = new WeightedSigmoidRiskModel(1.0, 0.0, 100);

		double score = model.compress(10.0);

		assertTrue(score > 0.0);
		assertTrue(score < 1.0);
	}

}
