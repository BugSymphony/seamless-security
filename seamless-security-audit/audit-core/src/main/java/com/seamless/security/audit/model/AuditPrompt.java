package com.seamless.security.audit.model;

import java.util.List;
import java.util.Map;

/**
 * AI 请求 Prompt 的审计信息。
 *
 * @author William Qin
 **/
public record AuditPrompt(

		/**
		 * Prompt 中包含的消息列表。 包括用户、系统和助手消息，顺序即建模时的输入顺序。
		 */
		List<AuditMessage> messages,

		/**
		 * Prompt 中使用的动态变量。 对于模板型 Prompt，该字段用于记录渲染前的变量值，便于审计重建。
		 */
		Map<String, Object> variables) {
}
