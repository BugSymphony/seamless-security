package com.seamless.security.guardrail.core.risk.aggregator;

import java.util.List;

import com.seamless.security.guardrail.core.risk.scorer.DetectorScore;

/**
 * 评分聚合器接口
 *
 * @author William Qin
 **/
public interface ScoreAggregator {

	/**
	 * 聚合检测结果
	 * @param detectorScores 检测结果列表
	 * @return 聚合后的分数
	 */
	AggregateScore aggregate(List<DetectorScore> detectorScores);

}
