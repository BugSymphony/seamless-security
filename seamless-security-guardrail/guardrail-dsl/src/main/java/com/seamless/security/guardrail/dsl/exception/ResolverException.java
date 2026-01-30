package com.seamless.security.guardrail.dsl.exception;

/**
 * 配置解析异常
 *
 * @author William Qin
 **/
public class ResolverException extends RuntimeException {

	public ResolverException() {
	}

	public ResolverException(String message) {
		super(message);
	}

	public ResolverException(String message, Throwable cause) {
		super(message, cause);
	}

}
