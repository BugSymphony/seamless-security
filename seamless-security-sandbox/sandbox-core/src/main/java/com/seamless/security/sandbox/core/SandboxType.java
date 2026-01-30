package com.seamless.security.sandbox.core;

/**
 * 沙箱类型
 *
 * @author William Qin
 **/
public enum SandboxType {

	/**
	 * 本地沙箱
	 */
	LOCAL,

	/**
	 * 容器沙箱
	 */
	DOCKER,

	/**
	 * WebAssembly 沙箱
	 */
	WASM,

}