package com.seamless.security.guardrail.core.risk.model.impl;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.seamless.security.guardrail.core.risk.model.RiskModel;
import com.seamless.security.guardrail.core.risk.model.ScoreSignal;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.core.util.CollectionUtils;

/**
 * 基于“证据递减累积”的风险数学模型
 *
 * @author William Qin
 **/
public class DecreasingCumulativeRiskModel implements RiskModel {

	/**
	 * 递减因子 (0,1)，越小递减越快 经验推荐值：0.6 ~ 0.8
	 */
	private final double decayFactor;

	private final double maxRaw;

	public DecreasingCumulativeRiskModel(double decayFactor, double maxRaw) {
		Assert.state(decayFactor > 0 && decayFactor < 1, "decayFactor must be in (0,1)");
		Assert.state(maxRaw > 0, "maxRawScore must be > 0");
		this.decayFactor = decayFactor;
		this.maxRaw = maxRaw;
	}

	@Override
	public double score(Collection<ScoreSignal> signals) {
		return aggregate(signals);
	}

	@Override
	public double aggregate(Collection<ScoreSignal> signals) {
		if (CollectionUtils.isEmpty(signals)) {
			return 0.0;
		}

		// 按证据强度排序
		List<Double> sortedContributions = signals.stream()
			.map(this::contribution)
			.sorted(Comparator.reverseOrder())
			.collect(Collectors.toList());

		// 递减累积
		double sum = 0.0;
		int index = 0;

		for (double c : sortedContributions) {
			double decay = Math.pow(decayFactor, index++);
			sum += c * decay;
		}

		return Math.min(sum, maxRaw);
	}

}
