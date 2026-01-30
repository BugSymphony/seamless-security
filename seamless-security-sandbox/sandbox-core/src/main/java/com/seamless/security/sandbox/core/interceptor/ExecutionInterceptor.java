package com.seamless.security.sandbox.core.interceptor;

import com.seamless.security.sandbox.core.exception.SandboxException;

/**
 * 命令执行拦截器
 *
 * @author William Qin
 **/
public interface ExecutionInterceptor {

	/**
	 * 在命令执行前进行拦截。
	 * @param command 即将执行的命令
	 * @throws SandboxException 拦截并拒绝执行
	 */
	void beforeExecute(String[] command) throws SandboxException;

}
