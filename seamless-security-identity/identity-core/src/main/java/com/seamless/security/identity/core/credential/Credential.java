package com.seamless.security.identity.core.credential;

/**
 * @author William Qin
 **/
public interface Credential {

	/**
	 * 凭证类型
	 * @return 凭证类型
	 */
	CredentialType type();

	/**
	 * 凭证ID
	 * <p>
	 * 一般由凭证信息自动生成唯一标识
	 * </p>
	 * @return 凭证ID
	 */
	String id();

}
