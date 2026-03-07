package com.seamless.security.identity.core.authentication;

import com.seamless.security.identity.api.Identity;

/**
 * 身份转换器
 *
 * <p>
 * 将认证快照转换为 Identity
 * </p>
 *
 * @param <T> 运行时身份模型
 * @author William Qin
 **/
public interface IdentityConverter<T extends Identity> {

	/**
	 * 是否支持当前快照类型
	 */
	boolean supports(AuthenticationSnapshot snapshot);

	/**
	 * 将认证快照转换为 Identity
	 */
	T convert(AuthenticationSnapshot snapshot);

}