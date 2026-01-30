package com.seamless.security.sandbox.spring.context;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.spring.proxy.SandboxProxy;

/**
 * Sandbox 执行上下文。
 *
 * <p>
 * 该类用于在一次受控的执行范围（通常是 {@code @Sandboxed} 方法调用） 内，维护 {@link SandboxProxy} 与其对应
 * {@link Sandbox} 实例之间的绑定关系。
 * </p>
 *
 * @author William Qin
 **/
public final class SandboxContext {

	/**
	 * 当前线程的 Sandbox 绑定上下文
	 * <p>
	 * Key：SandboxProxy（必须是同一实例） Value：该 Proxy 在当前执行上下文中对应的 Sandbox 实例
	 * </p>
	 */
	private static final ThreadLocal<Map<SandboxProxy, Sandbox>> CONTEXT = ThreadLocal.withInitial(HashMap::new);

	private SandboxContext() {
	}

	/**
	 * 将 Sandbox 与其 Proxy 绑定到当前执行上下文。
	 * <p>
	 * 通常在进入 @Sandboxed 方法时调用。
	 * </p>
	 * @param proxy SandboxProxy 实例（作为身份 key）
	 * @param sandbox 实际获取到的 Sandbox
	 */
	public static void bind(SandboxProxy proxy, Sandbox sandbox) {
		Objects.requireNonNull(proxy, "SandboxProxy must not be null");
		Objects.requireNonNull(sandbox, "Sandbox must not be null");
		CONTEXT.get().put(proxy, sandbox);
	}

	/**
	 * 获取当前执行上下文中，与指定 SandboxProxy 绑定的 Sandbox。
	 * @param proxy SandboxProxy 实例
	 * @return 当前上下文中的 Sandbox，若不存在则返回 {@code null}
	 */
	public static Sandbox current(SandboxProxy proxy) {
		return CONTEXT.get().get(proxy);
	}

	/**
	 * 判断当前线程是否已进入 Sandbox 执行上下文。
	 * <p>
	 * 用于防止拦截器重复进入。
	 * </p>
	 * @return 是否存在已绑定的 Sandbox
	 */
	public static boolean isActive() {
		return !CONTEXT.get().isEmpty();
	}

	/**
	 * 清空当前线程的 Sandbox 上下文。
	 * <p>
	 * 必须在一次 @Sandboxed 执行结束后调用， 否则可能导致 ThreadLocal 泄漏。
	 * </p>
	 */
	public static void clear() {
		CONTEXT.remove();
	}

}
