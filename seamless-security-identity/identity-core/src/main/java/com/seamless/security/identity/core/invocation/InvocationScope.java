package com.seamless.security.identity.core.invocation;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import com.seamless.security.identity.api.AuthorizationResolver;
import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.core.domain.DefaultSeamlessIdentity;

/**
 * 运行时调用作用域。
 *
 * <p>
 * InvocationScope 用于构建一次结构化调用， 支持身份继承、委托链构建、授权解析以及上下文栈管理。
 * <p>
 *
 * @author William Qin
 **/
public class InvocationScope {

	/**
	 * 创建运行时调用作用域。
	 * @return 运行时调用作用域
	 */
	public static InvocationSpec spec() {
		return new InvocationSpec();
	}

	/**
	 * 根调用入口。
	 *
	 * <p>
	 * 表示当前调用由指定身份发起。
	 * </p>
	 * @param caller 调用方
	 * @return 运行时调用作用域
	 */
	public static InvocationSpec as(Identity caller) {
		return new InvocationSpec(Objects.requireNonNull(caller, "caller must not be null"), null, null, null);
	}

	/**
	 * 嵌套委托入口。
	 *
	 * <p>
	 * 表示当前调用在已有运行时身份基础上， 再委托给新的执行者。
	 * </p>
	 * @param executor 执行者
	 * @return 运行时调用作用域
	 */
	public static InvocationSpec delegate(Identity executor) {
		return new InvocationSpec(null, Objects.requireNonNull(executor, "executor must not be null"), null, null);
	}

	public static class InvocationSpec {

		private Identity caller;

		private Identity executor;

		private AuthorizationResolver<Identity, Identity, Authority> resolver;

		private Map<String, Object> attributes;

		public InvocationSpec(Identity caller, Identity executor,
				AuthorizationResolver<Identity, Identity, Authority> resolver, Map<String, Object> attributes) {
			this.caller = caller;
			this.executor = executor;
			this.resolver = resolver;
			this.attributes = attributes == null ? new HashMap<>() : attributes;
		}

		public InvocationSpec() {
		}

		public InvocationSpec as(Identity caller) {
			// this.caller = Objects.requireNonNull(caller, "caller must not be null");
			this.caller = caller;
			return this;
		}

		public InvocationSpec delegate(Identity executor) {
			// this.executor = Objects.requireNonNull(executor, "executor must not be
			// null");
			this.executor = executor;
			return this;
		}

		public InvocationSpec using(AuthorizationResolver<Identity, Identity, Authority> resolver) {
			this.resolver = Objects.requireNonNull(resolver, "resolver must not be null");
			return this;
		}

		public InvocationSpec withAttributes(Map<String, Object> attributes) {
			Objects.requireNonNull(attributes, "attributes must not be null");
			this.attributes.putAll(attributes);
			return this;
		}

		public InvocationSpec withAttribute(String key, Object value) {
			Objects.requireNonNull(key, "key must not be null");
			this.attributes.put(key, value);
			return this;
		}

		/**
		 * 运行无返回值任务。
		 * @param action 任务
		 */
		public void run(Runnable action) {
			call(() -> {
				action.run();
				return null;
			});
		}

		/**
		 * 运行有返回值任务
		 * @param supplier 任务
		 * @param <T> 返回值类型
		 * @return 任务返回值
		 */
		public <T> T call(Supplier<T> supplier) {

			MutableInvocationContext invocationContext = InvocationContextHolder.mutableContext();

			// 委托身份：优先从当前运行时身份获取，否则使用指定 caller
			Identity principal = invocationContext.identity().orElse(caller);

			if (principal == null) {
				throw new IllegalStateException("No current identity and caller not specified.");
			}

			// 确定最终执行身份
			Identity runtimeIdentity;

			if (executor == null) {
				// 直接继承当前运行时身份
				runtimeIdentity = principal;
			}
			else {
				// 构建委托身份
				runtimeIdentity = DefaultSeamlessIdentity.delegate(principal, executor, resolver);
			}

			// 结构化入栈/出栈
			invocationContext.push(runtimeIdentity, attributes);

			try {
				return supplier.get();
			}
			finally {
				invocationContext.pop();
			}
		}

	}

}
