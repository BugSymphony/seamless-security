package com.seamless.security.sandbox.core;

/**
 * Sandbox 生命周期回调句柄
 *
 * <p>
 * 用于解耦 Sandbox 与其生命周期管理策略： - 普通 Sandbox：直接启动 / 停止 / 销毁底层资源 - 池化 Sandbox：将 Sandbox
 * 的释放、异常交由 Pool 处理
 * </p>
 *
 * @author William Qin
 **/
public interface SandboxHandle {

	/**
	 * Sandbox 成功启动后回调
	 */
	default void onStart() {
	}

	/**
	 * Sandbox 正常停止（用户主动 close / stop）
	 */
	void onStop();

	/**
	 * Sandbox 执行过程中发生不可恢复错误
	 * @param cause 异常原因
	 */
	void onError(Throwable cause);

}
