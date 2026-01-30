package com.seamless.security.identity.core.domain.token;

import java.io.Serializable;

import lombok.Builder;
import lombok.Data;

import com.seamless.security.identity.core.domain.user.BaseUser;
import com.seamless.security.identity.core.support.enums.AccessTokenType;

/**
 * JWT令牌信息
 *
 * @author William Qin
 **/
@Builder
@Data
public class JwtTokenClaims implements Serializable {

	private static final long serialVersionUID = -7066081324789582991L;

	/**
	 * 用户信息
	 */
	private BaseUser user;

	/**
	 * 访问令牌类型
	 */
	private AccessTokenType type;

	/**
	 * 令牌签发时间
	 */
	private long issuedAt;

	/**
	 * 令牌到期时间
	 */
	private long expiresAt;

}
