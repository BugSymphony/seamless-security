package com.seamless.security.identity.auth.service.token;

import com.seamless.security.identity.auth.domain.token.JwtTokenClaims;
import com.seamless.security.identity.auth.domain.token.JwtTokenCredential;
import com.seamless.security.identity.auth.support.enums.AccessTokenType;

/**
 * JWT编解码接口
 *
 * @author William Qin
 **/
public interface JwtService<T> {

	/**
	 * 编码
	 * @param type 访问令牌类型
	 * @param user 用户信息
	 * @return jwt令牌凭证
	 */
	JwtTokenCredential encode(AccessTokenType type, T user);

	/**
	 * 带过期时间编码
	 * @param type 访问令牌类型
	 * @param user 用户信息
	 * @param expiresAt 过期时间
	 * @return jwt令牌凭证
	 */
	JwtTokenCredential encode(AccessTokenType type, T user, long expiresAt);

	/**
	 * 解码
	 * @param token jwt令牌
	 * @return 用户信息
	 */
	JwtTokenClaims decode(String token);

	/**
	 * 验证并解码
	 * @param token jwt令牌
	 * @return 用户信息
	 */
	JwtTokenClaims validateAndDecode(String token);

}
