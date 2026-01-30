package com.seamless.security.guardrail.core.risk.model.impl;

import java.util.Collection;

import com.seamless.security.guardrail.core.risk.model.RiskModel;
import com.seamless.security.guardrail.core.risk.model.ScoreSignal;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.core.util.CollectionUtils;
import com.seamless.security.guardrail.core.util.ScoreUtils;

/**
 * 基于"加权求和 + Sigmoid"压缩的风险模型
 *
 * @author William Qin
 **/
public class WeightedSigmoidRiskModel implements RiskModel {

	/**
	 * 陡峭度
	 */
	private final double k;

	/**
	 * 风险拐点
	 */
	private final double theta;

	/**
	 * 防止极端放大
	 */
	private final double maxRaw;

	public WeightedSigmoidRiskModel(double k, double theta, double maxRaw) {
		Assert.state(k > 0, "k must be positive");
		Assert.state(maxRaw > 0, "maxRawScore must be positive");
		this.k = k;
		this.theta = theta;
		this.maxRaw = maxRaw;
	}

	@Override
	public double aggregate(Collection<ScoreSignal> signals) {
		if (CollectionUtils.isEmpty(signals)) {
			return 0.0;
		}

		double sum = 0.0;
		for (ScoreSignal signal : signals) {
			sum += contribution(signal);
		}
		return Math.min(sum, maxRaw);
	}

	@Override
	public double compress(double rawScore) {
		return ScoreUtils.sigmoid(k * (rawScore - theta));
	}

	@Override
	public double score(Collection<ScoreSignal> signals) {
		return compress(aggregate(signals));
	}

}