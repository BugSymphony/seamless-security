package com.seamless.security.access.core.policy.context.impl;

import java.io.Serializable;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.BeanResolver;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.EvaluationException;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.util.Assert;

import com.seamless.security.access.core.common.constants.Constants;
import com.seamless.security.access.core.policy.context.PolicyContext;
import com.seamless.security.access.core.policy.context.base.BasePolicyContext;

/**
 * 基于EL表达式的决策属性实现
 *
 * @author William Qin
 **/
public final class ExpressionPolicyContext extends BasePolicyContext implements PolicyContext, Serializable {

	private static final long serialVersionUID = -4936702304296256893L;

	private static final Logger logger = LoggerFactory.getLogger(ExpressionPolicyContext.class);

	private final EvaluationContext context;

	private final ExpressionParser parser;

	private ExpressionPolicyContext(EvaluationContext context, ExpressionParser parser, Object subject, Object resource,
			Object environment, String action) {
		super(subject, resource, environment, action);
		this.context = context;
		this.parser = parser;
		initEvaluationContext();
	}

	protected void initEvaluationContext() {
		this.context.setVariable(Constants.EVALUATION_POLICY_KEY_SUBJECT, subject);
		this.context.setVariable(Constants.EVALUATION_POLICY_KEY_RESOURCE, resource);
		this.context.setVariable(Constants.EVALUATION_POLICY_KEY_ENVIRONMENT, environment);
	}

	@Override
	public Object getAttribute(String name) {
		try {
			return parser.parseExpression(name).getValue(context);
		}
		catch (EvaluationException ex) {
			if (logger.isDebugEnabled()) {
				logger.warn("Failed to evaluate expression: " + name, ex);
			}
			return null;
		}
	}

	@Override
	public <T> T getAttribute(String name, Class<T> desiredResultType) {
		return parser.parseExpression(name).getValue(context, desiredResultType);
	}

	@Override
	public void addAdditionalAttribute(String name, Object value) {
		this.context.setVariable(name, value);
	}

	/**
	 * 创建一个基于SimpleEvaluationContext的策略上下文构建器
	 * @return 简单的策略上下文构建器
	 */
	public static SimpleExpressionBuilder simpleBuilder() {
		return new SimpleExpressionBuilder();
	}

	/**
	 * 创建一个基于StandardEvaluationContext的策略上下文parser构建器
	 * @return 标准策略上下文构建器
	 */
	public static StandardExpressionBuilder standardBuilder() {
		return new StandardExpressionBuilder();
	}

	public abstract static class Builder<T extends Builder> extends BasePolicyContextBuilder<T> {

		protected EvaluationContext evaluationContext;

		protected ExpressionParser parser;

		public Builder() {
			evaluationContext = SimpleEvaluationContext.forReadOnlyDataBinding().build();
			parser = new SpelExpressionParser();
		}

		public abstract T evaluationContext(EvaluationContext evaluationContext);

		public T expressionParser(ExpressionParser parser) {
			this.parser = parser;
			return (T) this;
		}

		@Override
		public ExpressionPolicyContext build() {
			preBuild();
			ExpressionPolicyContext context = new ExpressionPolicyContext(evaluationContext, parser, subject, resource,
					environment, action);
			initAdditionalAttribute(context);
			return context;
		}

		protected void preBuild() {
		}

		protected void initAdditionalAttribute(ExpressionPolicyContext expressionPolicyContext) {
			if (additionalAttributes != null) {
				for (Map.Entry<String, Object> entry : additionalAttributes.entrySet()) {
					expressionPolicyContext.addAdditionalAttribute(entry.getKey(), entry.getValue());
				}
			}
		}

	}

	/**
	 * 基于SimpleEvaluationContext的策略上下文构建器
	 */
	public static class SimpleExpressionBuilder extends Builder<SimpleExpressionBuilder> {

		@Override
		public SimpleExpressionBuilder evaluationContext(EvaluationContext evaluationContext) {
			Assert.isInstanceOf(SimpleEvaluationContext.class, evaluationContext);
			this.evaluationContext = evaluationContext;
			return this;
		}

	}

	/**
	 * 基于StandardEvaluationContext的策略上下文构建器
	 */
	public static class StandardExpressionBuilder extends Builder<StandardExpressionBuilder> {

		private BeanResolver beanResolver;

		private Map<String, Object> functions = new HashMap<>();

		public StandardExpressionBuilder() {
			this.evaluationContext = new StandardEvaluationContext();
			this.parser = new SpelExpressionParser();
		}

		@Override
		public StandardExpressionBuilder evaluationContext(EvaluationContext evaluationContext) {
			Assert.isInstanceOf(StandardEvaluationContext.class, evaluationContext);
			this.evaluationContext = evaluationContext;
			return this;
		}

		public StandardExpressionBuilder beanResolver(BeanResolver beanResolver) {
			this.beanResolver = beanResolver;
			return this;
		}

		public StandardExpressionBuilder registerFunction(String name, Method method) {
			functions.put(name, method);
			return this;
		}

		public StandardExpressionBuilder registerFunction(String name, MethodHandle methodHandle) {
			functions.put(name, methodHandle);
			return this;
		}

		@Override
		protected void preBuild() {
			StandardEvaluationContext standardEvaluationContext = (StandardEvaluationContext) evaluationContext;
			if (beanResolver != null) {
				standardEvaluationContext.setBeanResolver(beanResolver);
			}
			if (!functions.isEmpty()) {
				functions.forEach(standardEvaluationContext::setVariable);
			}
		}

	}

}
