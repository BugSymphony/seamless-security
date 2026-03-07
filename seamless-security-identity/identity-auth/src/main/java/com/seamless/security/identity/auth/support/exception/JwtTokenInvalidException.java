package com.seamless.security.identity.auth.support.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * Jwt Token Invalid Exception
 *
 * @author William Qin
 **/
public class JwtTokenInvalidException extends AuthenticationException {

	public JwtTokenInvalidException(String msg, Throwable cause) {
		super(msg, cause);
	}

	public JwtTokenInvalidException(String msg) {
		super(msg);
	}

}
