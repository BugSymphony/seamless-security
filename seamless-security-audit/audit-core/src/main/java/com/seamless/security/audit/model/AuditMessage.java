package com.seamless.security.audit.model;

/**
 * Prompt 或 Response 中的一条消息记录。
 *
 * @author William Qin
 **/
public record AuditMessage(

		/**
		 * 消息角色，例如 "user"、"assistant"、"system" 或工具名称。
		 */
		String role,

		/**
		 * 消息文本内容。 审计系统可以根据内容做敏感词过滤、离线分析等。
		 */
		String message

) {
}
