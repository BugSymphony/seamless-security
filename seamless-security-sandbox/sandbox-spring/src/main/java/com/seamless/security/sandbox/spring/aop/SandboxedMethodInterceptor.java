package com.seamless.security.sandbox.spring.aop;

import java.util.ArrayList;
import java.util.List;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.util.CollectionUtils;
import com.seamless.security.sandbox.spring.annotation.Sandboxed;
import com.seamless.security.sandbox.spring.context.SandboxContext;
import com.seamless.security.sandbox.spring.proxy.SandboxProxy;
import com.seamless.security.sandbox.spring.registry.SandboxResourceRegistry;
import com.seamless.security.sandbox.spring.proxy.supplier.SandboxSupplier;

/**
 * Sandboxed 注释方法拦截器
 *
 * <p>
 * 用于在方法执行过程中为每个相关的 {@link SandboxProxy} 提供沙箱实例。
 * </p>
 *
 * @author William Qin
 **/
public class SandboxedMethodInterceptor implements MethodInterceptor {

	private final SandboxResourceRegistry registry;

	public SandboxedMethodInterceptor(SandboxResourceRegistry registry) {
		this.registry = registry;
	}

	@Override
	public Object invoke(MethodInvocation invocation) throws Throwable {

		// 获取 Sandboxed 注解，必须存在 @Sandboxed
		Sandboxed sandboxed = invocation.getMethod().getAnnotation(Sandboxed.class);
		if (sandboxed == null) {
			return invocation.proceed();
		}

		// 获取目标对象，可能是代理对象
		Object target = invocation.getThis();

		// 避免重复进入
		if (SandboxContext.isActive()) {
			return invocation.proceed();
		}

		List<SandboxProxy> proxies = registry.getProxies(target);
		if (CollectionUtils.isEmpty(proxies)) {
			return invocation.proceed();
		}

		List<Sandbox> sandboxes = new ArrayList<>();

		try {
			// 获取每个代理的沙箱，并绑定到 SandboxContext
			for (SandboxProxy proxy : proxies) {
				SandboxSupplier supplier = proxy.supplier();
				Sandbox sandbox = supplier.acquire();
				sandboxes.add(sandbox);
				SandboxContext.bind(proxy, sandbox);
			}
			return invocation.proceed();
		}
		finally {

			// 确保方法执行完后释放所有沙箱实例
			if (sandboxed.autoRelease()) {
				for (int i = 0; i < proxies.size(); i++) {
					try {
						proxies.get(i).supplier().release(sandboxes.get(i));
					}
					catch (Exception e) {
						// swallow
					}
				}
			}

			// 清理当前线程的沙箱上下文
			SandboxContext.clear();
		}
	}

}