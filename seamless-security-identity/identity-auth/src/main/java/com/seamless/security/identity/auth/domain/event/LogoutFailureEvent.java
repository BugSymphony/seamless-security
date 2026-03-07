package com.seamless.security.identity.auth.domain.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author William Qin
 **/
public class LogoutFailureEvent extends ApplicationEvent {

	public LogoutFailureEvent(Object source) {
		super(source);
	}

}
