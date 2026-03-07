package com.seamless.security.identity.core.credential.impl;

import com.seamless.security.identity.core.credential.CredentialType;

/**
 * Oauth2 访问令牌凭证
 *
 * @author William Qin
 **/
public class JwtTokenCredential extends AccessTokenCredential {

	public JwtTokenCredential(String token) {
		super(token);
	}

	@Override
	public CredentialType type() {
		return CredentialType.JWT_TOKEN;
	}

}
