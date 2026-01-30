package com.seamless.security.identity.core.cache;

import org.springframework.cache.CacheManager;

/**
 * 增强缓存管理器
 *
 * @author William Qin
 **/
public interface EnhancedCacheManager extends CacheManager {

	default EnhancedCache getEnhancedCache(String name) {
		return (EnhancedCache) getCache(name);
	}

}
