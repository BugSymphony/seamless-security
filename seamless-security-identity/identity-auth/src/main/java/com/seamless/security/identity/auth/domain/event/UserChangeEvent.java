package com.seamless.security.identity.auth.domain.event;

import org.springframework.context.ApplicationEvent;

/**
 * 用户变更事件
 *
 * @author William Qin
 **/
public class UserChangeEvent extends ApplicationEvent {

	public UserChangeEvent(Object source) {
		super(source);
	}

}
