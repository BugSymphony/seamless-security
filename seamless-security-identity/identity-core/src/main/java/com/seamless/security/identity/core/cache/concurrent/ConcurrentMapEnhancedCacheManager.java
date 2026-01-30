package com.seamless.security.identity.core.cache.concurrent;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.cache.Cache;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

import com.seamless.security.identity.core.cache.EnhancedCacheManager;

/**
 * @author William Qin
 **/
public class ConcurrentMapEnhancedCacheManager extends ConcurrentMapCacheManager implements EnhancedCacheManager {

	public ConcurrentMapEnhancedCacheManager() {
	}

	public ConcurrentMapEnhancedCacheManager(String... cacheNames) {
		super(cacheNames);
	}

	@Override
	protected Cache createConcurrentMapCache(String name) {
		// 缓存值存储只能为引用，无序列化操作
		return new ConcurrentMapEnhancedCache(name, new ConcurrentHashMap(256), this.isAllowNullValues(), null);
	}

}
