package com.seamless.security.identity.auth.domain.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import com.seamless.security.identity.auth.domain.token.JwtTokenCredential;
import com.seamless.security.identity.auth.domain.user.StandardUser;

/**
 * @author William Qin
 **/
@Getter
public class LoginSuccessEvent extends ApplicationEvent {

	private final StandardUser user;

	private final JwtTokenCredential tokenCredential;

	public LoginSuccessEvent(Object source, StandardUser user, JwtTokenCredential tokenCredential) {
		super(source);
		this.user = user;
		this.tokenCredential = tokenCredential;
	}

}
