package com.seamless.security.identity.auth.cache.concurrent;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;

import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.core.serializer.support.SerializationDelegate;

import com.seamless.security.identity.auth.cache.EnhancedCache;

/**
 * @author William Qin
 **/
public class ConcurrentMapEnhancedCache extends ConcurrentMapCache implements EnhancedCache {

	public ConcurrentMapEnhancedCache(String name) {
		super(name);
	}

	public ConcurrentMapEnhancedCache(String name, boolean allowNullValues) {
		super(name, allowNullValues);
	}

	public ConcurrentMapEnhancedCache(String name, ConcurrentMap<Object, Object> store, boolean allowNullValues) {
		super(name, store, allowNullValues);
	}

	protected ConcurrentMapEnhancedCache(String name, ConcurrentMap<Object, Object> store, boolean allowNullValues,
			SerializationDelegate serialization) {
		super(name, store, allowNullValues, serialization);
	}

	@Override
	public void putWithTTL(Object key, Object value, long ttl, TimeUnit timeUnit) {
		// 暂时不支持 TTL
		put(key, value);
	}

	@Override
	public boolean exists(Object key) {
		if (get(key) != null) {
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
