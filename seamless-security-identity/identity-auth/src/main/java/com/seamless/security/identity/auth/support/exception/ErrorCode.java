package com.seamless.security.identity.auth.support.exception;

/**
 * 错误码接口
 *
 * @author William Qin
 **/
public interface ErrorCode {

	String name();

	String defaultMessage();

	String getMessage(Object... params);

	default int getResponseCode() {
		return 500;
	}

}
