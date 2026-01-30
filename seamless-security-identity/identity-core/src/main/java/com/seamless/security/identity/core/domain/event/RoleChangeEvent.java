package com.seamless.security.identity.core.domain.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author William Qin
 **/
public class RoleChangeEvent extends ApplicationEvent {

	public RoleChangeEvent(Object source) {
		super(source);
	}

}
