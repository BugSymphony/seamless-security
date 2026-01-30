package com.seamless.security.guardrail.core.risk.scorer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.seamless.security.guardrail.api.detector.DetectorResult;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.core.risk.model.RiskModel;
import com.seamless.security.guardrail.core.risk.model.ScoreSignal;

import com.seamless.security.guardrail.core.risk.severity.SeverityScoreProvider;
import com.seamless.security.guardrail.core.util.ScoreUtils;

/**
 * 默认 Detector 评分器
 *
 * @author William Qin
 **/
public class DefaultDetectorScorer implements DetectorScorer {

	/**
	 * 风险模型
	 **/
	private final RiskModel riskModel;

	/**
	 * 严重度评分器
	 **/
	private final SeverityScoreProvider severityScoreProvider;

	/**
	 * 文本长度平滑因子，用于防止短文本被单个命中过度放大
	 */
	private static final double LENGTH_SMOOTHING = 0.0;

	public DefaultDetectorScorer(RiskModel riskModel, SeverityScoreProvider severityScoreProvider) {
		this.riskModel = Objects.requireNonNull(riskModel, "riskModel can not be empty");
		this.severityScoreProvider = Objects.requireNonNull(severityScoreProvider,
				"severityScoreProvider can not be empty");
	}

	@Override
	public DetectorScore score(DetectorResult detectorResult) {

		// 无检测结果，默认评分为 SAFE
		if (detectorResult == null || detectorResult.getCount() == 0) {
			return DetectorScore.safe();
		}

		// 防止 textLength = 0 导致除零
		long textLength = Math.max(detectorResult.length(), 1);

		List<ScoreSignal> signals = new ArrayList<>();
		List<Hit> hits = detectorResult.hits();

		for (Hit hit : hits) {
			ScoreSignal signal = buildSignal(hit, textLength);
			if (signal != null) {
				signals.add(signal);
			}
		}

		if (signals.isEmpty()) {
			return DetectorScore.safe();
		}

		double score = riskModel.score(signals);

		// DetectorScore 的 severity 取命中中的最大严重度
		Severity maxSeverity = hits.stream()
			.map(hit -> hit.entry().severity())
			.max(Severity::compareTo)
			.orElse(Severity.SAFE);

		return DetectorScore.of(score, maxSeverity, detectorResult);
	}

	/**
	 * 将单个 Hit 转换为 ScoreSignal
	 * <p>
	 * ScoreSignal 的三个维度： - weight : 严重度权重 - magnitude : 命中强度（基于密度归一化） - confidence : 置信度
	 * [0,1]
	 * </p>
	 */
	protected ScoreSignal buildSignal(Hit hit, long textLength) {
		if (hit == null || hit.entry() == null) {
			return null;
		}

		double severityWeight = severityScoreProvider.scoreOf(hit.entry().severity());
		double magnitude = densityNormalize(hit, textLength);
		double confidence = ScoreUtils.clamp(hit.confidence());

		// magnitude 为 0 时，该命中对风险无贡献
		if (magnitude <= 0.0) {
			return null;
		}

		return new ScoreSignal(severityWeight, magnitude, confidence);
	}

	/**
	 * 密度归一化
	 * <p>
	 * 设计目的： - 防止短文本被单个命中过度放大 - 保留长文本中多命中的累积效应 - 保证单调性与稳定性
	 */
	protected double densityNormalize(Hit hit, long textLength) {
		int intervalLength = Math.max(hit.end() - hit.start(), 0);

		double raw = intervalLength / (textLength + LENGTH_SMOOTHING);
		raw = Math.min(raw, 1.0);

		// 非线性压缩，防止极端值
		return Math.sqrt(raw);
	}

}
