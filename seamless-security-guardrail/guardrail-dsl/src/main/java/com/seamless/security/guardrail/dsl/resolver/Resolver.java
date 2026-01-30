package com.seamless.security.guardrail.dsl.resolver;

import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;

/**
 * 配置解析器接口
 *
 * @author William Qin
 **/
public interface Resolver<SPEC, TARGET> {

	/**
	 * 解析配置
	 * @param spec 配置规范对象
	 * @param context 配置上下文
	 * @return 解析结果
	 */
	TARGET resolve(SPEC spec, AssemblyContext context);

}
