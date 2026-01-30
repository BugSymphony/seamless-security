package com.seamless.security.identity.core.cache.caffeine;

import com.github.benmanes.caffeine.cache.AsyncCache;
import org.springframework.cache.Cache;
import org.springframework.cache.caffeine.CaffeineCacheManager;

import com.seamless.security.identity.core.cache.EnhancedCacheManager;

/**
 * @author William Qin
 **/
public class CaffeineEnhancedCacheManager extends CaffeineCacheManager implements EnhancedCacheManager {

	public CaffeineEnhancedCacheManager() {
	}

	public CaffeineEnhancedCacheManager(String... cacheNames) {
		super(cacheNames);
	}

	@Override
	protected Cache adaptCaffeineCache(String name, com.github.benmanes.caffeine.cache.Cache<Object, Object> cache) {
		return new CaffeineEnhancedCache(name, cache, this.isAllowNullValues());
	}

	@Override
	protected Cache adaptCaffeineCache(String name, AsyncCache<Object, Object> cache) {
		return new CaffeineEnhancedCache(name, cache, this.isAllowNullValues());
	}

}
