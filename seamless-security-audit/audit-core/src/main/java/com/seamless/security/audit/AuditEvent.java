package com.seamless.security.audit;

/**
 * 审计事件
 *
 * @author William Qin
 **/
public interface AuditEvent<REQ, RES> {

	/**
	 * 审计事件ID
	 */
	String getId();

	/**
	 * 审计类型
	 */
	Type getType();

	/**
	 * 请求
	 */
	REQ getRequest();

	/**
	 * 响应
	 */
	RES getResponse();

	/**
	 * 审计类型
	 */
	public enum Type {

		/**
		 * 请求
		 */
		REQUEST,

		/**
		 * 方法
		 */
		METHOD,

		/**
		 * 语言模型客户端
		 */
		CHAT_CLIENT,

		/**
		 * 语言模型
		 */
		CHAT_MODEL,

		/**
		 * 图像模型
		 */
		IMAGE_MODEL,

		/**
		 * 嵌入模型
		 */
		EMBEDDING_MODEL,

		/**
		 * 工具
		 */
		TOOL

	}

	/**
	 * 操作状态
	 */
	public enum Status {

		/**
		 * 成功
		 */
		SUCCESS,

		/**
		 * 失败
		 */
		ERROR,

		/**
		 * 超时
		 */
		TIMEOUT,

		/**
		 * 阻塞
		 */
		BLOCKED

	}

}
