package com.seamless.security.identity.auth.cache;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.cache.Cache;
import org.springframework.lang.Nullable;

/**
 * 增强缓存
 *
 * @author William Qin
 **/
public interface EnhancedCache extends Cache {

	/**
	 * 缓存数据
	 * @param key 缓存key
	 * @param value 缓存value
	 * @param ttl 缓存时间
	 * @param timeUnit 时间单位
	 */
	void putWithTTL(Object key, @Nullable Object value, long ttl, TimeUnit timeUnit);

	/**
	 * 判断缓存是否存在
	 * @param key 缓存key
	 * @return 缓存是否存在
	 */
	boolean exists(Object key);

	/**
	 * 批量获取缓存数据
	 * @param keys 缓存key
	 * @param <T> 缓存数据类型
	 * @return 缓存数据
	 */
	<T> Map<Object, ValueWrapper> getAll(Iterable<Object> keys);

	/**
	 * 批量获取缓存数据
	 * @param keys 缓存key
	 * @param type 缓存数据类型
	 * @param <T> 缓存数据类型
	 * @return 缓存数据
	 */
	<T> Map<Object, T> getAll(Iterable<Object> keys, Class<T> type);

}
