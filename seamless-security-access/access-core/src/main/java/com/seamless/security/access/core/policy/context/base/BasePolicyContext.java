package com.seamless.security.access.core.policy.context.base;

import java.util.HashMap;
import java.util.Map;

import com.seamless.security.access.core.policy.context.PolicyContext;

/**
 * 决策属性基类
 *
 * @author William Qin
 **/
public abstract class BasePolicyContext implements PolicyContext {

	/**
	 * 用户主体
	 */
	protected final Object subject;

	/**
	 * 资源主体
	 */
	protected final Object resource;

	/**
	 * 环境属性
	 */
	protected final Object environment;

	protected final String action;

	/**
	 * 策略上下文构造函数
	 * @param subject 用户主体
	 * @param resource 资源主体
	 * @param environment 环境属性
	 * @param action 动作
	 */
	public BasePolicyContext(Object subject, Object resource, Object environment, String action) {
		this.subject = subject;
		this.resource = resource;
		this.environment = environment;
		this.action = action;
	}

	@Override
	public Object getSubject() {
		return subject;
	}

	@Override
	public Object getResource() {
		return resource;
	}

	@Override
	public Object getEnvironment() {
		return environment;
	}

	@Override
	public String getAction() {
		return action;
	}

	public abstract static class BasePolicyContextBuilder<T extends BasePolicyContextBuilder> {

		protected Object subject;

		protected Object resource;

		protected Object environment;

		protected String action;

		protected Map<String, Object> additionalAttributes;

		public T subject(Object subject) {
			this.subject = subject;
			return (T) this;
		}

		public T resource(Object resource) {
			this.resource = resource;
			return (T) this;
		}

		public T environment(Object environment) {
			this.environment = environment;
			return (T) this;
		}

		public T action(String action) {
			this.action = action;
			return (T) this;
		}

		public T additionalAttribute(String name, Object value) {
			if (additionalAttributes == null) {
				additionalAttributes = new HashMap<>();
			}
			additionalAttributes.put(name, value);
			return (T) this;
		}

		public abstract BasePolicyContext build();

	}

}
