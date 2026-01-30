package com.seamless.security.guardrail.core.risk.model.impl;

import java.util.Collection;

import com.seamless.security.guardrail.core.risk.model.RiskModel;
import com.seamless.security.guardrail.core.risk.model.ScoreSignal;
import com.seamless.security.guardrail.core.util.CollectionUtils;

/**
 * 线性风险模型
 * <p>
 * 无压缩，直接返回原始分数，主要用于测试对比。
 * </p>
 *
 * @author William Qin
 **/
public class LinearRiskModel implements RiskModel {

	@Override
	public double score(Collection<ScoreSignal> signals) {
		return aggregate(signals);
	}

	@Override
	public double aggregate(Collection<ScoreSignal> signals) {
		if (CollectionUtils.isEmpty(signals)) {
			return 0.0;
		}
		return signals.stream().mapToDouble(ScoreSignal::value).sum();
	}

}
