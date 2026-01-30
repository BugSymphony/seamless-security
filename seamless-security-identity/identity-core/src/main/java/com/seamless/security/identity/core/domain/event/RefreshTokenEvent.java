package com.seamless.security.identity.core.domain.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author William Qin
 **/
public class RefreshTokenEvent extends ApplicationEvent {

	public RefreshTokenEvent(Object source) {
		super(source);
	}

}
