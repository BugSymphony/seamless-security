package com.seamless.security.sandbox.core.provider;

import com.seamless.security.sandbox.core.SandboxType;
import com.seamless.security.sandbox.core.spec.SandboxSpec;

/**
 * 通用沙箱提供者接口
 * <p>
 * Provider 是 Sandbox 体系中实例创建的接口， 用于根据 {@link SandboxSpec} 生成某种形式的沙箱能力。
 * </p>
 *
 * <h2>设计说明</h2>
 * <ul>
 * <li>该接口本身不关心沙箱的生命周期管理，只负责“创建”</li>
 * <li>不同实现可创建：
 * <ul>
 * <li>单个沙箱实例（如 {@code SandboxProvider}）</li>
 * <li>沙箱容器池 / 资源池（如 {@code SandboxPoolProvider}）</li>
 * </ul>
 * </li>
 * </ul>
 *
 * @param <T> Provider 创建的目标类型 ， 包括沙箱实例和沙箱池两大类型
 * @param <S> Provider 支持的沙箱规范类型
 * @author William Qin
 */
public interface Provider<T, S extends SandboxSpec> {

	/**
	 * 返回该 Provider 主要支持的沙箱类型。
	 * <p>
	 * 用于在多 Provider 场景下进行快速路由与匹配， 通常与 {@link SandboxSpec#type()} 一一对应。
	 * </p>
	 * @return 该提供商支持的沙箱类型
	 */
	SandboxType type();

	/**
	 * 判断该 Provider 是否支持给定的沙箱规范。
	 * <p>
	 * 默认实现仅根据 {@link SandboxType} 进行匹配， 子类可根据需要覆盖此方法，实现更精细的能力判断
	 * </p>
	 * @param spec 沙箱规范
	 * @return 是否支持该规范
	 */
	default boolean supports(SandboxSpec spec) {
		return spec != null && spec.type() == type();
	}

	/**
	 * 根据给定的沙箱规范创建目标实例。
	 * @param spec 沙箱规范
	 * @return 创建的目标实例
	 * @throws Exception 创建失败时抛出
	 */
	T create(S spec) throws Exception;

}