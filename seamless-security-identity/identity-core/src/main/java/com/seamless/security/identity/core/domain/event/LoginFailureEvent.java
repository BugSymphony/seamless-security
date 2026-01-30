package com.seamless.security.identity.core.domain.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author William Qin
 **/
public class LoginFailureEvent extends ApplicationEvent {

	public LoginFailureEvent(Object source) {
		super(source);
	}

}
