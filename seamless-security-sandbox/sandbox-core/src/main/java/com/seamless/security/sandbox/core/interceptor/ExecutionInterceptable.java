package com.seamless.security.sandbox.core.interceptor;

/**
 * 表示 Sandbox 支持执行前拦截能力。
 *
 * @author William Qin
 */
public interface ExecutionInterceptable {

	/**
	 * 设置执行拦截器。
	 * @param interceptor
	 */
	void setExecutionInterceptor(ExecutionInterceptor interceptor);

}
