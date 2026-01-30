package com.seamless.security.access.core.policy.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * ABAC权限模型，标识实体类开启ABAC权限模型，且指定执行策略
 *
 * @author William Qin
 **/
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE, ElementType.METHOD })
public @interface FilterPolicy {

	/**
	 * 策略编码
	 * @return 策略编码
	 */
	String value();

}
