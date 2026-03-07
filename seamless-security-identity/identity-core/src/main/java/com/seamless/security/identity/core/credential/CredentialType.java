package com.seamless.security.identity.core.credential;

/**
 * @author William Qin
 **/
public enum CredentialType {

	/**
	 * 用户名密码凭证
	 */
	USERNAME_PASSWORD,

	/**
	 * OAuth2 / OpenID Connect 授权码或访问令牌
	 */
	OAUTH2_ACCESS_TOKEN,

	/**
	 * JWT JSON Web Token
	 */
	JWT_TOKEN,

	/**
	 * API Key 认证
	 */
	API_KEY,

}