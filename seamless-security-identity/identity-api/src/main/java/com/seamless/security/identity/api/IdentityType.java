package com.seamless.security.identity.api;

/**
 * 身份类型定义，用于标识 Identity 的主体类别。
 *
 * @author William Qin
 **/
public enum IdentityType {

	/**
	 * 人类用户身份。
	 *
	 * <p>
	 * 表示系统中的真实用户。 通常具备完整的业务权限集合， 也是委托行为中的最终责任主体。
	 * </p>
	 */
	USER,

	/**
	 * 机器人或 AI Agent 身份。
	 *
	 * <p>
	 * 表示自动化执行实体，例如： - AI Agent - Bot - Workflow Robot
	 * </p>
	 *
	 * <p>
	 * 通常作为 executor 存在， 权限应受到 principal 权限的裁剪限制。
	 * </p>
	 */
	ROBOT,

	/**
	 * 系统服务身份。
	 *
	 * <p>
	 * 表示内部系统组件或服务调用身份，例如： - 微服务 - 定时任务 - 后台调度器
	 * </p>
	 */
	SERVICE,

	/**
	 * 委托运行时身份。
	 *
	 * <p>
	 * 表示由多个 Identity 组合形成的运行时上下文身份。
	 * </p>
	 */
	DELEGATED,

	/**
	 * 匿名身份。
	 */
	ANONYMOUS

}
