package com.seamless.security.identity.core.authentication;

import java.time.Duration;

/**
 * 认证结果缓存接口
 *
 * @author William Qin
 **/
public interface AuthenticationSnapshotCache {

	/**
	 * 获取缓存数据
	 * @param cacheKey 缓存键
	 * @return 缓存数据
	 */
	AuthenticationSnapshot get(String cacheKey);

	/**
	 * 缓存数据
	 * @param cacheKey 缓存键
	 * @param snapshot 缓存数据
	 * @param ttl 缓存TTL
	 */
	void put(String cacheKey, AuthenticationSnapshot snapshot, Duration ttl);

	/**
	 * 删除缓存数据
	 * @param cacheKey 缓存键
	 */
	void evict(String cacheKey);

	/**
	 * 创建一个空缓存实例
	 * @return 空缓存实例
	 */
	static NopCache noop() {
		return new NopCache();
	}

	/**
	 * 空缓存实现
	 */
	class NopCache implements AuthenticationSnapshotCache {

		@Override
		public AuthenticationSnapshot get(String cacheKey) {
			return null;
		}

		@Override
		public void put(String cacheKey, AuthenticationSnapshot snapshot, Duration ttl) {
		}

		@Override
		public void evict(String cacheKey) {
		}

	}

}
