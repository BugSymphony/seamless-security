package com.seamless.security.audit.method;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.util.StringUtils;

import com.seamless.security.audit.util.StringUtil;

/**
 * 方法审计注解工具类
 *
 * @author William Qin
 **/
public class AuditAnnoUtils {

	/**
	 * 缓存注解信息
	 * @key: 类 + 方法
	 * @value: 注解信息
	 */
	private static final Map<String, Audit.AnnoInfo> ANNO_INFO_MAP = new ConcurrentHashMap<>();

	/**
	 * 获取审计注解信息
	 * @param clazz 类
	 * @param method 方法
	 * @return 注解信息
	 */
	public static Audit.AnnoInfo getAnnoInfo(Class clazz, Method method) {
		return ANNO_INFO_MAP.computeIfAbsent(getKey(clazz, method), k -> loadAnnoInfo(clazz, method));
	}

	/**
	 * 加载审计注解信息
	 * @param clazz 类
	 * @param method 方法
	 * @return 注解信息
	 */
	public static Audit.AnnoInfo loadAnnoInfo(Class clazz, Method method) {
		// 获取注解信息
		Audit anno = method.getAnnotation(Audit.class);
		if (anno == null) {
			return null;
		}
		// 没有模块名称，则使用类名下划线格式
		String module = Optional.ofNullable(anno.module())
			.filter(StringUtils::hasText)
			.orElseGet(() -> StringUtil.camelToUnderline(clazz.getSimpleName()));

		// 没有操作名称，则使用方法名下划线格式
		String operation = Optional.ofNullable(anno.value())
			.filter(StringUtils::hasText)
			.orElseGet(() -> StringUtil.camelToUnderline(method.getName()));

		return new Audit.AnnoInfo(module, operation, anno.resource(), anno.args(), anno.operationType());
	}

	/**
	 * 获取缓存key
	 * @param clazz 类
	 * @param method 方法
	 * @return 缓存key
	 */
	public static String getKey(Class clazz, Method method) {
		return clazz.getName() + "." + method.getName();
	}

}
