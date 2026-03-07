package com.seamless.security.identity.auth.domain.dto;

import java.io.Serializable;

import lombok.Builder;
import lombok.Data;

/**
 * @author William Qin
 **/
@Builder
@Data
public class LoginResponse implements Serializable {

	private static final long serialVersionUID = -6058536520020359668L;

	/**
	 * 访问令牌
	 */
	private String accessToken;

	/**
	 * 刷新令牌
	 */
	private String refreshToken;

	/**
	 * 令牌颁发时间
	 */
	private long issuedAt;

	/**
	 * 令牌过期时间
	 */
	private long expiresAt;

}
