package com.seamless.security.sandbox.core.exception;

/**
 * 沙箱异常
 *
 * @author William Qin
 **/
public class SandboxException extends RuntimeException {

	public SandboxException(Throwable cause) {
		super(cause);
	}

	public SandboxException(String message) {
		super(message);
	}

	public SandboxException(String message, Throwable cause) {
		super(message, cause);
	}

}
