package com.seamless.security.sandbox.core.spec;

import java.util.Optional;

import com.seamless.security.sandbox.core.SandboxType;

/**
 * Sandbox 的最小声明规范
 * <p>
 * 该接口是所有 Sandbox 的统一语义锚点，主要用于：
 * <ul>
 * <li>根据 {@link #type()} 选择对应的 Sandbox 实现（SPI 路由）</li>
 * <li>决定 Sandbox 是否支持池化以及池化的并发边界</li>
 * </ul>
 *
 * @author William Qin
 **/
public interface SandboxSpec {

	/**
	 * Sandbox 类型标识
	 * @return Sandbox 类型
	 */
	SandboxType type();

	/**
	 * Sandbox 逻辑标识名
	 * <p>
	 * 用于唯一标识一类 Sandbox 配置或实例分组，而非具体的物理实例。
	 * </p>
	 *
	 * <ul>
	 * <li>对于非池化：表示该 Sandbox 的实例名称</li>
	 * <li>对于<池化 Sandbox<：表示 Sandbox Pool 的名称</li>
	 * </ul>
	 * @return 沙箱名称
	 */
	default String name() {
		return null;
	}

	/**
	 * Sandbox 的工作空间目录。
	 * @return 沙箱工作空间
	 */
	String workspace();

	/**
	 * 是否启用执行拦截能力。
	 *
	 * <p>
	 * 仅表示 Sandbox 在构建时是否需要启用拦截点， 并不包含任何拦截规则或实现。
	 * </p>
	 */
	default boolean enableExecutionInterceptor() {
		return false;
	}

	/**
	 * Sandbox 的池化规范（可选）
	 * @return 可选的 Sandbox 池化规范
	 */
	Optional<SandboxPoolSpec> pool();

}
