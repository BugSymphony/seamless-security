package com.seamless.security.guardrail.core.risk.scorer;

import java.util.List;
import java.util.Map;

import com.seamless.security.guardrail.api.detector.DetectorResult;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.model.Severity;

/**
 * 检测结果评分
 *
 * @author William Qin
 **/
public record DetectorScore(double score, Severity severity, DetectorResult detectorResult,
		Map<String, Double> factors) {

	private static final DetectorScore SAFE = new DetectorScore(0, Severity.SAFE, null, null);

	public boolean isSafe() {
		return SAFE.equals(this) || Severity.SAFE.equals(severity);
	}

	public String getDetectorId() {
		return (detectorResult != null) ? detectorResult().detectorId() : null;
	}

	public List<Hit> getHits() {
		return (detectorResult != null) ? detectorResult().hits() : null;
	}

	public static DetectorScore safe() {
		return SAFE;
	}

	public static DetectorScore of(double score, Severity severity, DetectorResult detectorResult) {
		return new DetectorScore(score, severity, detectorResult, null);
	}

}
