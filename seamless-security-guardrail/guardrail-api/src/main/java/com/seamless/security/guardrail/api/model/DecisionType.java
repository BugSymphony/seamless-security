package com.seamless.security.guardrail.api.model;

/**
 * 决策动作类型
 *
 * @author William Qin
 */
public enum DecisionType {

	/**
	 * 风险可接受，正常放行
	 */
	ALLOW,

	/**
	 * 降级处理
	 * <p>
	 * 风险可疑，允许但以受限能力执行 如：截断内容、降低权限、返回安全替代结果
	 * </p>
	 */
	DEGRADE,

	/**
	 * 风险不确定，需要人工或异步复审
	 */
	REVIEW,

	/**
	 * 风险不可接受，直接拦截
	 */
	BLOCK

}
