package com.seamless.security.sandbox.core.resolver;

import com.seamless.security.sandbox.core.spec.SandboxSpec;

/**
 * 抽象解析器
 *
 * @param <T> 目标类型
 * @author William Qin
 **/
public interface Resolver<T> {

	/**
	 * 解析
	 * @param spec 沙箱规范
	 * @return 具体目标实例 （沙箱实例、沙箱池）
	 */
	<C extends T> C resolve(SandboxSpec spec);

}
