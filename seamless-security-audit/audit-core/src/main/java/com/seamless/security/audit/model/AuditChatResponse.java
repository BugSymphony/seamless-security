package com.seamless.security.audit.model;

import java.util.List;

/**
 * AI 模型返回结果的审计记录。
 *
 * @author William Qin
 **/
public record AuditChatResponse(

		/**
		 * 模型返回的消息列表。 对于多段消息的模型输出，按顺序记录完整内容。
		 */
		List<AuditMessage> messages,

		/**
		 * 模型最终输出的文本。 当模型返回多个消息时，该字段通常为最后一条 assistant 消息的内容。
		 */
		String outputText) {
}