package com.seamless.security.identity.auth.domain.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import com.seamless.security.identity.auth.domain.user.StandardUser;

/**
 * @author William Qin
 **/
@Getter
public class LogoutSuccessEvent extends ApplicationEvent {

	private final StandardUser user;

	public LogoutSuccessEvent(Object source, StandardUser user) {
		super(source);
		this.user = user;
	}

}
