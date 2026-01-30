package com.seamless.security.identity.core.domain.token;

import java.io.Serializable;

import lombok.Builder;
import lombok.Data;

import com.seamless.security.identity.core.support.enums.AccessTokenType;

/**
 * JWT令牌凭证
 *
 * @author William Qin
 **/
@Builder
@Data
public class JwtTokenCredential implements Serializable {

	private static final long serialVersionUID = 7337671874691437863L;

	/**
	 * 令牌
	 */
	private String token;

	/**
	 * 访问令牌类型
	 */
	private AccessTokenType type;

	/**
	 * 发行期
	 */
	private long issuedAt;

	/**
	 * 失效期
	 */
	private long expiresAt;

}
