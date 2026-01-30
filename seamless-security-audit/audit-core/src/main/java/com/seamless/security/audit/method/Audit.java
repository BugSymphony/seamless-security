package com.seamless.security.audit.method;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import lombok.Builder;

import com.seamless.security.audit.event.AuditMethodEvent;

/**
 * 方法审计注解
 *
 * @author William Qin
 **/
@Target({ ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface Audit {

	/**
	 * 操作名称，默认为方法名
	 */
	String value() default "";

	/**
	 * 操作模块名称，默认为所在类名
	 */
	String module() default "";

	/**
	 * 操作资源名称，比如更新用户对象时，即操作资源为用户对象ID
	 */
	String resource() default "";

	/**
	 * 方法参数，参数为空则忽略参数保留
	 */
	String[] args() default {};

	/**
	 * 操作类型，包括新增、修改、删除、查询、登录、登出
	 */
	AuditMethodEvent.OperationType operationType() default AuditMethodEvent.OperationType.UPDATE;

	/**
	 * 注解信息
	 */
	@Builder
	public record AnnoInfo(String module, String operation, String resource, String[] args,
			AuditMethodEvent.OperationType operationType) {
	}

}
