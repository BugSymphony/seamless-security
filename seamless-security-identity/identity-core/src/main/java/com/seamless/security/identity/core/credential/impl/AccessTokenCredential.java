package com.seamless.security.identity.core.credential.impl;

import com.seamless.security.identity.core.credential.Credential;

/**
 * 访问令牌凭证
 *
 * @author William Qin
 **/
public abstract class AccessTokenCredential implements Credential {

	/**
	 * 访问令牌
	 */
	private final String token;

	public AccessTokenCredential(String token) {
		this.token = token;
	}

	@Override
	public String id() {
		return type() + ":" + token;
	}

}