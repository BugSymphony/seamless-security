package com.seamless.security.sandbox.spring.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 沙箱资源注解
 *
 * @author William Qin
 **/

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SandboxResource {

	/**
	 * 沙箱资源池名称
	 */
	String pool() default "";

	/**
	 * 沙箱资源 provisioning 策略
	 */
	Provisioning provisioning() default Provisioning.POOLED;

	/**
	 * 沙箱资源 provisioning 策略
	 */
	enum Provisioning {

		/**
		 * 池化
		 */
		POOLED,
		/**
		 * 独立
		 */
		STANDALONE

	}

}