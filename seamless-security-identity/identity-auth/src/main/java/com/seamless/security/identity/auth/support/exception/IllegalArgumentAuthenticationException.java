package com.seamless.security.identity.auth.support.exception;

import java.io.Serial;

import org.springframework.security.core.AuthenticationException;

/**
 * 认证阶段非法参数异常
 *
 * @author William Qin
 **/
public class IllegalArgumentAuthenticationException extends AuthenticationException {

	@Serial
	private static final long serialVersionUID = 2319689369742504410L;

	public IllegalArgumentAuthenticationException(String msg, Throwable cause) {
		super(msg, cause);
	}

	public IllegalArgumentAuthenticationException(String msg) {
		super(msg);
	}

}
