package com.seamless.security.audit;

/**
 * @author William Qin
 **/
public class AuditException extends RuntimeException {

	private static final long serialVersionUID = -1299702823317286328L;

	public AuditException(String message) {
		super(message);
	}

	public AuditException(String message, Throwable cause) {
		super(message, cause);
	}

}
