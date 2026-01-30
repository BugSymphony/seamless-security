package com.seamless.security.guardrail.api.pipeline;

import com.seamless.security.guardrail.api.engine.GuardrailDecision;

/**
 * 决策转换器
 *
 * @author William Qin
 **/
public interface DecisionTransformer {

	/**
	 * 是否转换
	 * @param decision 待转换的决策
	 * @return 是否转换
	 */
	boolean shouldTransform(GuardrailDecision decision);

	/**
	 * 转换
	 * @param decision 待转换的决策
	 * @return 转换后的决策
	 */
	GuardrailDecision transform(GuardrailDecision decision);

}
