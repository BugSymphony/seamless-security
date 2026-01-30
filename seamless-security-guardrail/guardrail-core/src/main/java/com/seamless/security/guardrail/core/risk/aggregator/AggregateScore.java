package com.seamless.security.guardrail.core.risk.aggregator;

import java.util.List;

import lombok.Builder;

import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.core.risk.scorer.DetectorScore;

/**
 * 评分聚合器结果
 *
 * @author William Qin
 **/
@Builder
public record AggregateScore(

		/**
		 * 0~1 综合评分
		 */
		double score,

		/**
		 * 最高违规等级
		 */
		Severity highestSeverity,

		/**
		 * 是否触发红线
		 */
		boolean redLine,

		/**
		 * 每个检测器评分明细
		 */
		List<DetectorScore> detectorScores) {

	private static final AggregateScore SAFE = new AggregateScore(0.0, Severity.SAFE, false, List.of());

	public static AggregateScore safe() {
		return SAFE;
	}

	public boolean isSafe() {
		return SAFE.equals(this) || highestSeverity == Severity.SAFE;
	}

}
