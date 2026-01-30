package com.seamless.security.sandbox.core.spec;

/**
 * 池化 Sandbox Spec
 *
 * @author William Qin
 */
public interface SandboxPoolSpec {

	/**
	 * 最大可并发使用的 Sandbox 数
	 */
	int maxActive();

}
