package com.seamless.security.identity.core.domain.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author William Qin
 **/
public class PermissionChangeEvent extends ApplicationEvent {

	private final Type type;

	public PermissionChangeEvent(Object source, Type type) {
		super(source);
		this.type = type;
	}

	public static enum Type {

		FUNCTION, MENU, DATA;

	}

}
