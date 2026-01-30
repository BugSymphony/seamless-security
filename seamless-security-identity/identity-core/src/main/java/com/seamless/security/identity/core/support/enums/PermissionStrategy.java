package com.seamless.security.identity.core.support.enums;

/**
 * 用户权限获取策略
 *
 * @author William Qin
 **/
public enum PermissionStrategy {

	/**
	 * 动态聚合
	 * <p>
	 * 用户角色 => 角色权限 => 用户权限
	 * </p>
	 */
	DYNAMIC_AGGREGATION,

	/**
	 * 直接查询
	 */
	DIRECT_QUERY;

}
