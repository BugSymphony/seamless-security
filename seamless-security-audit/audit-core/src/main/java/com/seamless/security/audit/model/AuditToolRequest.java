package com.seamless.security.audit.model;

/**
 * 工具调用请求
 *
 * @author William Qin
 **/
public record AuditToolRequest(
		/**
		 * 工具名称
		 */
		String toolName,

		/**
		 * 描述
		 */
		String description,

		/**
		 * 输入参数
		 */
		String arguments) {
}
