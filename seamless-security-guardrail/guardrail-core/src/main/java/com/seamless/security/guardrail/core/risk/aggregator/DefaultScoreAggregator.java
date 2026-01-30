package com.seamless.security.guardrail.core.risk.aggregator;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.core.risk.model.RiskModel;
import com.seamless.security.guardrail.core.risk.model.ScoreSignal;
import com.seamless.security.guardrail.core.risk.scorer.DetectorScore;
import com.seamless.security.guardrail.core.util.CollectionUtils;
import com.seamless.security.guardrail.core.util.ScoreUtils;

/**
 * 基于检测器权重的评分聚合器
 *
 * @author William Qin
 **/
public class DefaultScoreAggregator implements ScoreAggregator {

	/**
	 * 风险模型
	 */
	private final RiskModel riskModel;

	/**
	 * 检测器权重表（detectorId -> weight）
	 * <p>
	 * - 不要求归一化 - 不存在的 detector 使用默认权重
	 * </p>
	 */
	private final Map<String, Double> detectorWeights;

	public DefaultScoreAggregator(RiskModel riskModel) {
		this(riskModel, Collections.emptyMap());
	}

	public DefaultScoreAggregator(RiskModel riskModel, Map<String, Double> detectorWeights) {
		this.riskModel = Objects.requireNonNull(riskModel, "riskModel must not be null");
		this.detectorWeights = detectorWeights != null ? Collections.unmodifiableMap(detectorWeights)
				: Collections.emptyMap();
	}

	@Override
	public AggregateScore aggregate(List<DetectorScore> detectorScores) {

		if (CollectionUtils.isEmpty(detectorScores)) {
			return AggregateScore.safe();
		}

		// 1. 红线检查
		Severity maxSeverity = detectorScores.stream()
			.map(DetectorScore::severity)
			.max(Severity::compareTo)
			.orElse(Severity.SAFE);

		boolean redLine = maxSeverity == Severity.CRITICAL;

		if (redLine) {
			// 触发红线：直接裁决，不再进行评分
			return AggregateScore.builder()
				.highestSeverity(Severity.CRITICAL)
				.redLine(true)
				.detectorScores(detectorScores)
				.build();
		}

		// 2. 分等级聚合
		List<ScoreSignal> signals = detectorScores.stream()
			.filter(ds -> !ds.isSafe() && ds.score() > 0)
			.map(this::buildSignal)
			.filter(Objects::nonNull)
			.toList();

		if (signals.isEmpty()) {
			return AggregateScore.safe();
		}

		// 3. 评分
		double rawScore = riskModel.score(signals);
		double score = ScoreUtils.clamp(rawScore);

		return AggregateScore.builder()
			.score(score)
			.highestSeverity(maxSeverity)
			.detectorScores(detectorScores)
			.build();
	}

	protected ScoreSignal buildSignal(DetectorScore detectorScore) {

		double score = detectorScore.score();
		if (score <= 0) {
			return null;
		}

		double weight = detectorWeights.getOrDefault(detectorScore.getDetectorId(), 1.0);

		return new ScoreSignal(score, weight, 1.0 // 聚合阶段默认置信度
		);
	}

}
