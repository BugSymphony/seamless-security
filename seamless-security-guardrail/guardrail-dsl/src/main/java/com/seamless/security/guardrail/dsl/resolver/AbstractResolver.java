package com.seamless.security.guardrail.dsl.resolver;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ServiceLoader;

import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.core.util.StringUtils;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.exception.ResolverException;
import com.seamless.security.guardrail.dsl.spi.ComponentFactory;

/**
 * 抽象配置解析器（Resolver 基类）
 * <p>
 * Resolver 本身是无状态的，SPI 在初始化阶段一次性加载并缓存。
 * </p>
 *
 * @author William Qin
 **/
public abstract class AbstractResolver<SPEC, TARGET, SPI extends ComponentFactory> implements Resolver<SPEC, TARGET> {

	/**
	 * SPI key -> SPI 实例映射
	 */
	protected final Map<String, SPI> spiMap;

	protected AbstractResolver(Class<SPI> spiType) {
		Assert.notNull(spiType, "spiType must not be null");
		this.spiMap = loadFactories(spiType);
	}

	/**
	 * 将 Spec 解析为最终的运行时对象
	 * @param spec Spec
	 * @param context 创建时使用的上下文
	 * @return 运行时对象
	 */
	@Override
	public final TARGET resolve(SPEC spec, AssemblyContext context) {
		Assert.notNull(spec, "spec must not be null");
		Assert.notNull(context, "context must not be null");

		String key = resolveKey(spec);
		if (!StringUtils.hasText(key)) {
			throw new ResolverException(getClass().getSimpleName() + " resolveKey returned empty key, spec=" + spec);
		}

		SPI spi = spiMap.get(key);
		if (spi == null) {
			throw new ResolverException(getClass().getSimpleName() + " cannot resolve spec, no SPI found for key=" + key
					+ ", availableKeys=" + spiMap.keySet());
		}

		return create(spi, spec, context);
	}

	/**
	 * 从 SPI 中提取唯一 key
	 * @param spi SPI
	 * @return key SPI 标识 KEY
	 */
	protected String keyOf(SPI spi) {
		return spi.key();
	}

	/**
	 * 从 Spec 中提取匹配 key
	 * @param spec Spec
	 * @return key SPI 匹配 KEY
	 */
	protected abstract String resolveKey(SPEC spec);

	/**
	 * 创建最终运行时对象
	 * @param spi SPI
	 * @param spec Spec
	 * @param context 创建时使用的上下文
	 * @return 运行时对象
	 */
	protected abstract TARGET create(SPI spi, SPEC spec, AssemblyContext context);

	/**
	 * 加载 SPI
	 * @param spiType SPI 类型
	 * @return SPI 列表
	 */
	protected Map<String, SPI> loadFactories(Class<SPI> spiType) {
		Map<String, SPI> map = new LinkedHashMap<>();

		ServiceLoader.load(spiType).forEach(factory -> {
			String key = keyOf(factory);
			if (map.containsKey(key)) {
				throw new IllegalStateException("Duplicate SPI key detected: " + key);
			}
			map.put(key, factory);
		});

		return Collections.unmodifiableMap(map);
	}

}
