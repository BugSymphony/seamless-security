package com.seamless.security.identity.core.credential.impl;

import com.seamless.security.identity.core.credential.Credential;
import com.seamless.security.identity.core.credential.CredentialType;

/**
 * 用户名密码凭证
 *
 * @author William Qin
 **/
public record UsernamePasswordCredential(
		/**
		 * 用户名
		 */
		String username,

		/**
		 * 密码
		 */
		String password) implements Credential {

	@Override
	public CredentialType type() {
		return CredentialType.USERNAME_PASSWORD;
	}

	@Override
	public String id() {
		return type() + ":" + username + ":" + password;
	}
}