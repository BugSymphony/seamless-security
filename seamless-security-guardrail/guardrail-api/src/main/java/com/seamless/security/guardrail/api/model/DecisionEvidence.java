package com.seamless.security.guardrail.api.model;

import java.util.List;

import com.seamless.security.guardrail.api.detector.Hit;

/**
 * 决策证据
 *
 * @author William Qin
 **/
public record DecisionEvidence(String detectorId, double score, Severity severity, List<Hit> hits) {

	public static DecisionEvidence of(String detectorId, double score, Severity severity, List<Hit> hits) {
		return new DecisionEvidence(detectorId, score, severity, hits);
	}

}
