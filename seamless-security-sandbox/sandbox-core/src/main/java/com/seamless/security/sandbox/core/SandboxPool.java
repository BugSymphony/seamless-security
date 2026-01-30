package com.seamless.security.sandbox.core;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.exception.SandboxException;

/**
 * 容器池接口
 * <p>
 * SandboxPool 管理可复用的 Sandbox 实例的生命周期。 客户端仅通过 acquire / release / destroy 与池交互，
 * 不需要关心底层实例如何创建或销毁。
 * </p>
 *
 * @author William Qin
 **/
public interface SandboxPool<T extends Sandbox> extends AutoCloseable {

	/**
	 * 获取一个 Sandbox 实例。
	 * <p>
	 * 可能会阻塞直到实例可用。
	 * </p>
	 * @return 获取到的 Sandbox
	 * @throws SandboxException 获取失败
	 * @throws InterruptedException 当前线程被中断
	 */
	T acquire() throws SandboxException, InterruptedException;

	/**
	 * 获取一个 Sandbox 实例，带超时。
	 * @param timeout 最长等待时间
	 * @return 获取到的 Sandbox
	 * @throws SandboxException 获取失败
	 * @throws TimeoutException 超时
	 * @throws InterruptedException 当前线程被中断
	 */
	T acquire(Duration timeout) throws SandboxException, TimeoutException, InterruptedException;

	/**
	 * 归还 Sandbox。
	 * @param sandbox 归还的 Sandbox
	 */
	void release(T sandbox);

	/**
	 * 销毁 Sandbox（异常或不可复用）。
	 * <p>
	 * 通常在执行异常或 Sandbox 状态异常时调用。
	 * </p>
	 * @param sandbox 待销毁的 Sandbox
	 */
	void destroy(T sandbox);

	/**
	 * Pool 名称
	 */
	String getName();

	/**
	 * Pool 关闭，释放所有资源
	 */
	@Override
	void close();

}