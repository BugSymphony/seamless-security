package com.seamless.security.identity.auth.service.token;

import com.seamless.security.identity.auth.domain.token.RefreshToken;

/**
 * 刷新令牌服务
 *
 * @author William Qin
 **/
public interface RefreshTokenService {

	/**
	 * 保存刷新令牌
	 * @param refreshToken
	 * @return 刷新令牌
	 */
	RefreshToken save(RefreshToken refreshToken);

	/**
	 * 删除刷新令牌
	 * @param token
	 */
	void delete(String token);

	/**
	 * 查询刷新令牌
	 * @param token
	 * @return 刷新令牌
	 */
	RefreshToken findRefreshTokenByToken(String token);

}
