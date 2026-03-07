package com.seamless.security.identity.core.domain;

import com.seamless.security.identity.api.Authority;

/**
 * @author William Qin
 **/
public record SimpleAuthority(String authority) implements Authority {

	public static SimpleAuthority of(String authority) {
		return new SimpleAuthority(authority);
	}
}
