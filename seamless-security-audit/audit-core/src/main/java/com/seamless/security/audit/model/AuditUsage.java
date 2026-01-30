package com.seamless.security.audit.model;

/**
 * 模型调用的 Token 使用情况，用于成本审计与性能统计。
 *
 * @author William Qin
 **/
public record AuditUsage(

		/**
		 * Prompt 输入部分消耗的 Tokens 数。
		 */
		Integer promptTokens,
		/**
		 * 模型输出部分消耗的 Tokens 数。
		 */
		Integer completionTokens,
		/**
		 * Tokens 总消耗量。
		 */
		Integer totalTokens

) {
}
