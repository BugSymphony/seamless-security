package com.seamless.security.identity.auth.cache.redis;

import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.lang.Nullable;

import com.seamless.security.identity.auth.cache.EnhancedCacheManager;

/**
 * @author William Qin
 **/
public class RedisEnhancedCacheManager extends RedisCacheManager implements EnhancedCacheManager {

	public RedisEnhancedCacheManager(RedisCacheWriter cacheWriter, RedisCacheConfiguration defaultCacheConfiguration) {
		super(cacheWriter, defaultCacheConfiguration);
	}

	@Override
	protected RedisEnhancedCache createRedisCache(String name, RedisCacheConfiguration cacheConfiguration) {
		return new RedisEnhancedCache(name, this.getCacheWriter(), this.resolveCacheConfiguration(cacheConfiguration));
	}

	private RedisCacheConfiguration resolveCacheConfiguration(@Nullable RedisCacheConfiguration cacheConfiguration) {
		return cacheConfiguration != null ? cacheConfiguration : this.getDefaultCacheConfiguration();
	}

}
