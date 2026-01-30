package com.seamless.security.guardrail.core.risk.model;

/**
 * 风险信号
 *
 * @author William Qin
 **/
public record ScoreSignal(
		/**
		 * 权重（严重度、Detector 权重等）
		 */
		double weight,
		/**
		 * 强度（命中次数 / DetectorScore / 密度等）
		 */
		double magnitude, /**
							 * 置信度 [0,1]
							 */
		double confidence) {

	public double value() {
		return weight * magnitude * confidence;
	}
}
