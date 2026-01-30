package com.seamless.security.audit.model;

/**
 * AI 调用的会话上下文信息，用于串联整个链路的审计数据。
 *
 * @author William Qin
 **/
public record AuditContext(

		/**
		 * 链路追踪ID
		 */
		String traceId,

		/**
		 * 多轮会话 ID，用于区分同一用户或同一 AI Agent 的不同对话会话。
		 */
		String conversationId,

		/**
		 * 当前轮次 ID，用于标识一次独立的 Chat/Tool/Method 调用。
		 */
		String turnId,

		/**
		 * 当前会话的轮数，从 1 开始递增。
		 */
		long turnNumber

) {
}
