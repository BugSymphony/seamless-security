package com.seamless.security.sandbox.spring.proxy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Objects;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.spring.context.SandboxContext;
import com.seamless.security.sandbox.spring.proxy.supplier.SandboxSupplier;

/**
 * Sandbox 代理
 *
 * <p>
 * 该代理本身并不持有具体的 {@link Sandbox} 实例， 而是在方法调用时，从 {@link SandboxContext} 中解析 当前线程 /
 * 当前调用上下文所绑定的 Sandbox。
 * </p>
 *
 * @author William Qin
 **/
public class SandboxProxy implements InvocationHandler {

	private final SandboxSupplier supplier;

	public SandboxProxy(SandboxSupplier supplier) {
		this.supplier = supplier;
	}

	public SandboxSupplier supplier() {
		return supplier;
	}

	@Override
	public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
		Sandbox sandbox = SandboxContext.current(this);

		if (sandbox == null) {
			throw new IllegalStateException("Sandbox not active. Missing @Sandboxed or SandboxContext initialization.");
		}

		// 直接转发给当前上下文中的 Sandbox
		return method.invoke(sandbox, args);
	}

	public static Sandbox create(InvocationHandler handler) {
		Objects.requireNonNull(handler, "InvocationHandler must not be null");

		return (Sandbox) Proxy.newProxyInstance(Sandbox.class.getClassLoader(), new Class[] { Sandbox.class }, handler);
	}

	public static Sandbox create(SandboxSupplier supplier) {
		return create(new SandboxProxy(supplier));
	}

}