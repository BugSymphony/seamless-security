package com.seamless.security.identity.core.cache.caffeine;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.github.benmanes.caffeine.cache.AsyncCache;
import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.NullValue;
import org.springframework.util.CollectionUtils;

import com.seamless.security.identity.core.cache.EnhancedCache;

/**
 * Caffeine缓存
 *
 * @author William Qin
 **/
public class CaffeineEnhancedCache extends CaffeineCache implements EnhancedCache {

	public CaffeineEnhancedCache(String name, Cache<Object, Object> cache) {
		super(name, cache);
	}

	public CaffeineEnhancedCache(String name, Cache<Object, Object> cache, boolean allowNullValues) {
		super(name, cache, allowNullValues);
	}

	public CaffeineEnhancedCache(String name, AsyncCache<Object, Object> cache, boolean allowNullValues) {
		super(name, cache, allowNullValues);
	}

	@Override
	public void putWithTTL(Object key, Object value, long ttl, TimeUnit timeUnit) {
		// Caffeine 不支持每个条目单独设置 TTL
		// 使用统一的过期时间策略
		this.put(key, value);
	}

	@Override
	public boolean exists(Object key) {
		Object value = this.get(key);
		return null != value && NullValue.INSTANCE != value;
	}

	@Override
	public <T> Map<Object, ValueWrapper> getAll(Iterable<Object> keys) {
		Map<Object, Object> values = getNativeCache().getAllPresent(keys);
		if (CollectionUtils.isEmpty(values)) {
			return null;
		}
		Map<Object, ValueWrapper> valueWrappers = new HashMap<>(values.size());
		for (Map.Entry<Object, Object> entry : values.entrySet()) {
			valueWrappers.put(entry.getKey(), toValueWrapper(entry.getValue()));
		}
		return valueWrappers;
	}

	@Override
	public <T> Map<Object, T> getAll(Iterable<Object> keys, Class<T> type) {
		Map<Object, Object> values = getNativeCache().getAllPresent(keys);
		if (CollectionUtils.isEmpty(values)) {
			return null;
		}
		// check type
		for (Map.Entry<Object, Object> entry : values.entrySet()) {
			Object value = entry.getValue();
			if (value != null && !type.isInstance(entry.getValue())) {
				throw new IllegalArgumentException("Value for key " + entry.getKey() + " is not of type " + type);
			}
		}
		return (Map<Object, T>) values;
	}

}
