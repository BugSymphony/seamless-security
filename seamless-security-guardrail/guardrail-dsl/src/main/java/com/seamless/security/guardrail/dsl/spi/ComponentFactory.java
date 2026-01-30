package com.seamless.security.guardrail.dsl.spi;

import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;

/**
 * 配置工厂接口
 *
 * @author William Qin
 **/
public interface ComponentFactory<T, S> {

	/**
	 * DSL 中使用的 type
	 */
	String key();

	/**
	 * 创建运行时组件
	 */
	T create(S spec, AssemblyContext context);

}
