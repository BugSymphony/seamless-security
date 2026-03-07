package com.seamless.security.identity.core.credential.impl;

import com.seamless.security.identity.core.credential.CredentialType;

/**
 * Oauth2 访问令牌凭证
 *
 * @author William Qin
 **/
public class Oauth2AccessTokenCredential extends AccessTokenCredential {

	public Oauth2AccessTokenCredential(String token) {
		super(token);
	}

	@Override
	public CredentialType type() {
		return CredentialType.OAUTH2_ACCESS_TOKEN;
	}

}
