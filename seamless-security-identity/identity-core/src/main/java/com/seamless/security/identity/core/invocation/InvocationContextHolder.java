package com.seamless.security.identity.core.invocation;

import com.seamless.security.identity.api.InvocationContext;

/**
 * 运行时上下文持有者
 *
 * <p>
 * 基于 ThreadLocal 维护调用栈， 保证每个线程拥有独立的 InvocationContext。
 * </p>
 *
 * @author William Qin
 **/
public class InvocationContextHolder {

	private static final ThreadLocal<MutableInvocationContext> HOLDER = ThreadLocal
		.withInitial(DefaultInvocationContext::new);

	private InvocationContextHolder() {
	}

	/**
	 * 返回当前调用上下文。
	 *
	 * <p>
	 * 如果当前线程尚未初始化调用上下文， 实现可以返回一个空上下文实例。
	 * </p>
	 * @return 当前调用上下文
	 */
	public static InvocationContext getContext() {
		// TODO 暂时不用 Faced 模式
		return HOLDER.get();
	}

	/**
	 * 返回可变调用上下文。
	 * @return 可变调用上下文
	 */
	static MutableInvocationContext mutableContext() {
		return HOLDER.get();
	}

	public static void clear() {
		HOLDER.remove();
	}

}
