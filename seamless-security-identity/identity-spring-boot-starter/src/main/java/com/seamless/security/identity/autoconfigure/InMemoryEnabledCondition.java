package com.seamless.security.identity.autoconfigure;

import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * 内存模式条件
 *
 * @author William Qin
 **/
public class InMemoryEnabledCondition extends SpringBootCondition {

	@Override
	public ConditionOutcome getMatchOutcome(ConditionContext context, AnnotatedTypeMetadata metadata) {
		Environment environment = context.getEnvironment();
		Boolean clientEnabled = environment.getProperty("seamless.in-memory.enabled", Boolean.class, true);
		if (clientEnabled != null && !clientEnabled) {
			return ConditionOutcome
				.noMatch("InMemory is not enabled, please add @EnableInMemory to your configuration class");
		}
		return ConditionOutcome.match();
	}

}
