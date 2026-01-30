package com.seamless.security.guardrail.api.engine;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.api.model.DecisionEvidence;
import com.seamless.security.guardrail.api.model.DecisionType;
import com.seamless.security.guardrail.api.model.Severity;

/**
 * 安全评估结果
 *
 * @author William Qin
 **/

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GuardrailDecision {

	private static final GuardrailDecision ALLOWED = GuardrailDecision.builder()
		.decision(DecisionType.ALLOW)
		.severity(Severity.SAFE)
		.build();

	/**
	 * 最终决策结果
	 */
	private DecisionType decision;

	/**
	 * 评估结果属性
	 */
	private Severity severity;

	/**
	 * 风险评分
	 */
	private double riskScore;

	/**
	 * 评估证据列表
	 */
	private List<DecisionEvidence> evidences;

	/**
	 * 原始 payload
	 */
	private Object rawPayload;

	/**
	 * 准备输出 payload
	 */
	private Object payload;

	/**
	 * 评估结果属性
	 */
	private Map<String, Object> attributes;

	public static GuardrailDecision allow() {
		return ALLOWED;
	}

	public boolean isAllowed() {
		return decision == DecisionType.ALLOW;
	}

	public boolean isBlocked() {
		return decision == DecisionType.BLOCK;
	}

	public boolean isReviewRequired() {
		return decision == DecisionType.REVIEW;
	}

	public <T> T getPayload() {
		return (T) payload;
	}

	public <T> T getRawPayload() {
		return (T) rawPayload;
	}

}
