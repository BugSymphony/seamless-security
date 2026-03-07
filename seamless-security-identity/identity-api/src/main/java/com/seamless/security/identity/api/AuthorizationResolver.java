package com.seamless.security.identity.api;

import java.util.Collection;

/**
 * AuthorizationResolver 用于在“委托关系”下解析最终生效的授权信息
 *
 * @author William Qin
 **/
public interface AuthorizationResolver<E, P, S extends Authority> {

	/**
	 * 解析在当前委托关系下生效的授权信息。
	 * @param executor 执行者（机器人 / Service ）
	 * @param principal 授权责任人（必须是用户）
	 * @return 生效的授权信息，用于后续访问控制或权限校验
	 */
	Collection<? extends S> resolveEffectiveAuthorization(E executor, P principal);

}