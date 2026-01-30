package com.seamless.security.identity.core.cache.redis;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.lang.Nullable;

import com.seamless.security.identity.core.cache.EnhancedCache;

/**
 * Redis缓存
 *
 * @author William Qin
 **/
public class RedisEnhancedCache extends RedisCache implements EnhancedCache {

	public RedisEnhancedCache(String name, RedisCacheWriter cacheWriter, RedisCacheConfiguration cacheConfiguration) {
		super(name, cacheWriter, cacheConfiguration);
	}

	@Override
	public void putWithTTL(Object key, Object value, long ttl, TimeUnit timeUnit) {
		Object cacheValue = this.processAndCheckValue(value);
		byte[] binaryKey = this.createAndConvertCacheKey(key);
		byte[] binaryValue = this.serializeCacheValue(cacheValue);
		Duration timeToLive = ttl > 0 ? Duration.ofMillis(timeUnit.toMillis(ttl)) : null;
		this.getCacheWriter().put(this.getName(), binaryKey, binaryValue, timeToLive);
	}

	private byte[] createAndConvertCacheKey(Object key) {
		return this.serializeCacheKey(this.createCacheKey(key));
	}

	private Object processAndCheckValue(@Nullable Object value) {
		Object cacheValue = this.preProcessCacheValue(value);
		if (this.nullCacheValueIsNotAllowed(cacheValue)) {
			throw new IllegalArgumentException(
					"Cache '%s' does not allow 'null' values; Avoid storing null via '@Cacheable(unless=\"#result == null\")' or configure RedisCache to allow 'null' via RedisCacheConfiguration"
						.formatted(this.getName()));
		}
		else {
			return cacheValue;
		}
	}

	private boolean nullCacheValueIsNotAllowed(@Nullable Object cacheValue) {
		return cacheValue == null && !this.isAllowNullValues();
	}

	@Override
	public boolean exists(Object key) {
		byte[] binaryKey = this.createAndConvertCacheKey(key);
		if (this.getCacheWriter().get(this.getName(), binaryKey) != null) {
			return true;
		}
		return false;
	}

	@Override
	public <T> Map<Object, ValueWrapper> getAll(Iterable<Object> keys) {
		throw new UnsupportedOperationException();
	}

	@Override
	public <T> Map<Object, T> getAll(Iterable<Object> keys, Class<T> type) {
		throw new UnsupportedOperationException();
	}

}
