package com.seamless.security.identity.auth.domain.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author William Qin
 **/
public class JwtAuthSuccessEvent extends ApplicationEvent {

	private Object user;

	public JwtAuthSuccessEvent(Object source, Object user) {
		super(source);
		this.user = user;
	}

	public Object getUser() {
		return user;
	}

}
