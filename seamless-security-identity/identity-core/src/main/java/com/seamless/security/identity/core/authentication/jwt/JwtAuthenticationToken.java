package com.seamless.security.identity.core.authentication.jwt;

import java.io.Serial;
import java.util.Collections;

import org.springframework.security.authentication.AbstractAuthenticationToken;

/**
 * @author William Qin
 */
public class JwtAuthenticationToken extends AbstractAuthenticationToken {

	@Serial
	private static final long serialVersionUID = 1267688359116840470L;

	private String token;

	public JwtAuthenticationToken(String token) {
		super(Collections.emptyList());
		this.token = token;
	}

	public String getToken() {
		return token;
	}

	@Override
	public Object getCredentials() {
		return token;
	}

	@Override
	public Object getPrincipal() {
		return token;
	}

}
