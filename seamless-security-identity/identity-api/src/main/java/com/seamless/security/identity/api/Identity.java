package com.seamless.security.identity.api;

import java.util.Collection;
import java.util.Map;

/**
 * 运行时身份模型。
 *
 * <p>
 * Identity 表示系统中一个已经确定的主体， 可用于认证结果承载、授权判断、审计记录等场景。
 * </p>
 *
 * <p>
 * Identity 本身不关心认证过程， 也不限定授权模型（可支持 RBAC、ABAC、页面权限、资源权限等）。
 * </p>
 *
 * @author William Qin
 **/
public interface Identity {

	/**
	 * 唯一身份标识。
	 *
	 * <p>
	 * 在同一 Identity 域内必须唯一。 可为用户ID、系统ID、AgentID 等。
	 * </p>
	 * @return 唯一身份标识
	 */
	String id();

	/**
	 * 身份名称。
	 *
	 * <p>
	 * 通常用于展示或日志记录， 不作为安全判断依据。
	 * </p>
	 * @return 身份名称
	 */
	String name();

	/**
	 * 身份类型。
	 *
	 * <p>
	 * 用于区分不同主体类别，例如： USER, ROBOT, SERVICE, DELEGATED 等。
	 * </p>
	 * @return 身份类型
	 */
	IdentityType type();

	/**
	 * 当前身份所拥有的能力集合。
	 * @return 扩展属性集合
	 */
	Collection<? extends Authority> authorities();

	/**
	 * 扩展属性集合。
	 * @return 扩展属性集合
	 */
	Map<String, Object> attributes();

	/**
	 * 当前身份是否是委托身份。
	 * @return 是否是委托身份
	 */
	default boolean isDelegated() {
		return type() == IdentityType.DELEGATED;
	}

}
