package com.seamless.security.identity.api;

import java.util.function.Supplier;

/**
 * 身份提供者
 *
 * @author William Qin
 **/
@FunctionalInterface
public interface IdentityProvider<T extends Identity> extends Supplier<T> {

	/**
	 * 获取当前身份
	 * @return 当前身份
	 */
	@Override
	T get();

}
