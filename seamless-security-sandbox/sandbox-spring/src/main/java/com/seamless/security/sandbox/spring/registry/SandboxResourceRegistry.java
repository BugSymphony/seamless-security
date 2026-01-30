package com.seamless.security.sandbox.spring.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.aop.support.AopUtils;

import com.seamless.security.sandbox.spring.proxy.SandboxProxy;

/**
 * Sandbox 资源注册表。
 *
 * @author William Qin
 */
public class SandboxResourceRegistry {

	/**
	 * 目标 Bean 类型 → 该类型声明的 SandboxProxy 列表
	 */
	private final Map<Class<?>, List<SandboxProxy>> proxies = new ConcurrentHashMap<>();

	public void register(Object bean, SandboxProxy proxy) {
		Objects.requireNonNull(bean, "bean must not be null");
		Objects.requireNonNull(proxy, "SandboxProxy must not be null");

		Class<?> targetClass = AopUtils.getTargetClass(bean);

		// 确保并发安全地添加 proxy
		proxies.compute(targetClass, (k, existing) -> {
			if (existing == null) {
				List<SandboxProxy> list = new ArrayList<>();
				list.add(proxy);
				return list;
			}
			existing.add(proxy);
			return existing;
		});
	}

	/**
	 * 获取与指定目标对象关联的所有 SandboxProxy。
	 * @param target 当前方法调用的目标对象
	 * @return SandboxProxy 列表，若不存在则返回空列表
	 */
	public List<SandboxProxy> getProxies(Object target) {
		Objects.requireNonNull(target, "target must not be null");

		Class<?> targetClass = AopUtils.getTargetClass(target);
		List<SandboxProxy> list = proxies.get(targetClass);

		return (list != null ? List.copyOf(list) : List.of());
	}

}