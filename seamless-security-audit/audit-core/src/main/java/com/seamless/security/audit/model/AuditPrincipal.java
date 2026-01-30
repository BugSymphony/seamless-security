package com.seamless.security.audit.model;

/**
 * 操作主体信息
 *
 * @author William Qin
 **/
public record AuditPrincipal(

		/**
		 * 主体类型
		 */
		PrincipalType type,

		/**
		 * 主体标识
		 */
		String principal,

		/**
		 * 主体IP
		 */
		String ip) {

	/**
	 * 主体类型
	 */
	public enum PrincipalType {

		/**
		 * 用户
		 */
		USER,

		/**
		 * 机器人
		 */
		BOT

	}
}
