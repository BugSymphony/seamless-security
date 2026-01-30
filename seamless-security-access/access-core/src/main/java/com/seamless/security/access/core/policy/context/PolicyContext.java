package com.seamless.security.access.core.policy.context;

/**
 * 决策属性，主要用于决策依据。
 *
 * @author William Qin
 **/
public interface PolicyContext {

	/**
	 * 获取用户主体
	 * @return 用户主体
	 */
	Object getSubject();

	/**
	 * 获取资源主体
	 * @return 资源主体
	 */
	Object getResource();

	/**
	 * 获取环境主体
	 *
	 * <p>
	 * 一般可以动态获取
	 * </p>
	 * @return 环境主体
	 */
	Object getEnvironment();

	/**
	 * 获取操作
	 * @return 操作
	 */
	String getAction();

	/**
	 * 获取属性
	 * @param name 属性名称
	 * @return 属性值
	 */
	Object getAttribute(String name);

	/**
	 * 获取属性
	 * @param name 属性名称
	 * @param desiredResultType 期望的属性类型
	 * @param <T> 条件类型
	 * @return 获取的属性值
	 */
	<T> T getAttribute(String name, Class<T> desiredResultType);

	/**
	 * 添加额外的属性
	 * @param name 属性名称
	 * @param value 属性值
	 */
	void addAdditionalAttribute(String name, Object value);

}
