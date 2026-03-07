package com.seamless.security.identity.auth.support.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * 账号类型异常
 *
 * @author William Qin
 **/
public class AccountTypeException extends AuthenticationException {

	public AccountTypeException(String msg) {
		super(msg);
	}

	public AccountTypeException(String msg, Throwable cause) {
		super(msg, cause);
	}

}
