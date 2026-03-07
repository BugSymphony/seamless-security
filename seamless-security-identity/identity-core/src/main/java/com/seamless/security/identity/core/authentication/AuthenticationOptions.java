package com.seamless.security.identity.core.authentication;

import java.time.Duration;

/**
 * 认证选项
 *
 * @author William Qin
 **/
public class AuthenticationOptions {

	/**
	 * 是否启用缓存
	 */
	private boolean cacheEnabled = true;

	/**
	 * 是否强制刷新
	 */
	private boolean forceRefresh = false;

	/**
	 * 自定义缓存TTL
	 */
	private Duration ttl;

	public boolean isCacheEnabled() {
		return cacheEnabled;
	}

	public boolean isForceRefresh() {
		return forceRefresh;
	}

	public Duration getTtl() {
		return ttl;
	}

	public static AuthenticationOptions defaults() {
		return new AuthenticationOptions();
	}

}
