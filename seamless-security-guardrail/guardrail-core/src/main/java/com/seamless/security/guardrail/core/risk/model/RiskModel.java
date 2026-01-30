package com.seamless.security.guardrail.core.risk.model;

import java.util.Collection;

/**
 * 风险累积数学模型
 *
 * @author William Qin
 **/
public interface RiskModel {

	/**
	 * 最终评分
	 * @param signals 信号列表
	 */
	double score(Collection<ScoreSignal> signals);

	/**
	 * 获取单个风险贡献
	 * @param signal 信号
	 * @return 贡献度
	 */
	default double contribution(ScoreSignal signal) {
		return signal.value();
	}

	/**
	 * 聚合多个风险贡献，得到原始风险分
	 * @param signals 信号列表
	 * @return 原始风险分
	 */
	double aggregate(Collection<ScoreSignal> signals);

	/**
	 * 压缩原始风险分到 [0,1]
	 * @param rawScore 原始风险分
	 * @return 压缩后的风险分
	 */
	default double compress(double rawScore) {
		return rawScore;
	}

}