package com.seamless.security.identity.core.authentication;

import java.util.Map;

import com.seamless.security.identity.core.credential.Credential;

/**
 * 认证请求
 *
 * @param <C> 具体凭证类型
 * @author William Qin
 **/
public interface AuthenticationRequest<C extends Credential> {

	/**
	 * 本次认证所使用的凭证信息
	 * @return 认证凭证
	 */
	C credential();

	/**
	 * 获取认证配置（认证中心地址、认证方式等）。
	 * @return 认证配置
	 */
	AuthenticationProfile profile();

	/**
	 * 获取认证选项
	 * @return 认证选项
	 */
	AuthenticationOptions options();

	/**
	 * 获取扩展属性（只读）
	 * @return 不可变属性Map
	 */
	Map<String, Object> attributes();

	/**
	 * 获取指定属性
	 * @param key 属性名
	 * @return 属性值
	 */
	default Object getAttribute(String key) {
		return attributes() == null || attributes().isEmpty() ? null : attributes().get(key);
	}

	/**
	 * 判断是否存在指定属性。
	 * @param key 属性名
	 * @return true 表示存在
	 */
	default boolean hasAttribute(String key) {
		return attributes() != null && !attributes().isEmpty() && attributes().containsKey(key);
	}

}