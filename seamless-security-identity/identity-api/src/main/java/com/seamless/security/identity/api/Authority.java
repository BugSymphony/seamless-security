package com.seamless.security.identity.api;

/**
 * 被授予的访问能力抽象。
 *
 * <p>
 * Authority 表示一个主体所拥有的能力标识。 它是授权判断的最小单元。
 * </p>
 *
 * @author William Qin
 **/
public interface Authority {

	/**
	 * 能力标识
	 *
	 * <p>
	 * 应作为权限判断的唯一依据， 推荐采用前缀或命名空间方式区分不同类型能力。
	 * </p>
	 *
	 * <p>
	 * 示例：
	 * </p>
	 * <ul>
	 * <li>ROLE_ADMIN</li>
	 * <li>PERM_ORDER_READ</li>
	 * <li>tenantA:ROLE_ADMIN</li>
	 * </ul>
	 * @return 能力标识
	 */
	String authority();

}
