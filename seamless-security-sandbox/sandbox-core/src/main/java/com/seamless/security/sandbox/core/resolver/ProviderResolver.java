package com.seamless.security.sandbox.core.resolver;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.stream.Collectors;

import org.slf4j.Logger;

import com.seamless.security.sandbox.core.SandboxType;
import com.seamless.security.sandbox.core.exception.SandboxException;
import com.seamless.security.sandbox.core.provider.Provider;
import com.seamless.security.sandbox.core.spec.SandboxSpec;
import com.seamless.security.sandbox.core.util.Assert;

/**
 * 抽象 Provider 解析器（Resolver 基础实现）
 * <h2>解析策略</h2>
 * <ul>
 * <li>快速路径：根据 {@link SandboxType} 直接映射 Provider</li>
 * <li>回退路径：当快速路径不可用或不支持时，遍历所有 Provider， 查找第一个 {@link Provider#supports(SandboxSpec)} 返回
 * true 的实现</li>
 * </ul>
 *
 * @param <T> Resolver 解析得到的目标类型（如 Sandbox / SandboxPool）
 * @param <P> Provider 的具体类型
 * @author William Qin
 **/
public abstract class ProviderResolver<T, P extends Provider> implements Resolver<T> {

	/**
	 * 按 SandboxType 直接映射的 Provider。
	 */
	private Map<SandboxType, P> providersByType;

	/**
	 * 所有已注册的 Provider 列表。
	 * <p>
	 * 1. 用于 fallback 搜索 2. 不用强绑定类型
	 * </p>
	 */
	private List<P> providers;

	public ProviderResolver(Class<P> spiType) {
		init(loadProviders(spiType));
	}

	public ProviderResolver(List<P> providers) {
		init(providers);
	}

	/**
	 * 创建 Sandbox 实例。
	 * <p>
	 * 调用流程： 先按 type 找到目标 provider，如果不存在， 从备选 provider 中寻找支持的 provider。
	 * </p>
	 * @param spec 沙箱规范
	 * @param <C> 实际返回类型
	 * @return 沙箱实例
	 */
	@SuppressWarnings("unchecked")
	@Override
	public <C extends T> C resolve(SandboxSpec spec) {
		Objects.requireNonNull(spec, "sandboxSpec must not be null");
		SandboxType type = spec.type();
		Objects.requireNonNull(type, "sandboxSpec.type must not be null");

		// 按类型查找 provider
		P provider = providersByType.get(type);
		if (provider == null || !provider.supports(spec)) {

			// fallback 搜索
			for (P p : providers) {
				if (p.supports(spec)) {
					provider = p;
				}
			}
		}

		if (provider == null) {
			throw new SandboxException("No SandboxProvider registered for type: " + type);
		}

		try {
			return (C) provider.create(spec);
		}
		catch (Exception e) {
			throw new SandboxException("Failed to create Sandbox for type: " + type, e);
		}
	}

	/**
	 * 初始化 Provider 集合。
	 * @param providers 待初始化的 Provider 列表
	 */
	protected void init(List<P> providers) {
		Assert.notEmpty(providers, "Sandbox providers must not be empty");

		// 构建 type -> provider 映射，若重复则直接抛异常
		Map<SandboxType, P> map = providers.stream()
			.collect(Collectors.toMap(P::type, p -> p, (existing, duplicate) -> {
				throw new IllegalStateException(
						String.format("Multiple SandboxProvider registered for type %s: %s and %s", existing.type(),
								existing.getClass().getName(), duplicate.getClass().getName()));
			},
					// 使用EnumMap提高查询效率
					() -> new EnumMap<>(SandboxType.class)));

		this.providersByType = Collections.unmodifiableMap(map);
		this.providers = Collections.unmodifiableList(providers);
		getLogger().info("Sandbox providers: {}",
				providers.stream().map(P::getClass).map(Class::getName).collect(Collectors.joining(",")));
	}

	/**
	 * 通过 SPI 加载 Provider 实现。
	 */
	protected List<P> loadProviders(Class<P> spiType) {
		return ServiceLoader.load(spiType).stream().map(ServiceLoader.Provider::get).collect(Collectors.toList());
	}

	protected abstract Logger getLogger();

}
