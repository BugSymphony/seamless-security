package com.seamless.security.identity.auth.domain.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author William Qin
 **/
public class JwtAuthFailureEvent extends ApplicationEvent {

	public JwtAuthFailureEvent(Object source) {
		super(source);
	}

}
