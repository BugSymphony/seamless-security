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
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Sandboxed {

	/**
	 * 是否自动释放资源。
	 *
	 * <p>
	 * 默认为 true，即自动释放资源。
	 * </p>
	 */
	boolean autoRelease() default true;

}