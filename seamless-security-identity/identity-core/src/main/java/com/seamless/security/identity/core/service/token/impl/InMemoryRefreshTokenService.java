package com.seamless.security.identity.core.service.token.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.seamless.security.identity.core.domain.token.RefreshToken;
import com.seamless.security.identity.core.service.token.RefreshTokenService;

/**
 * @author William Qin
 **/
public class InMemoryRefreshTokenService implements RefreshTokenService {

	private final Map<String, RefreshToken> REFRESH_TOKENS = new ConcurrentHashMap<>();

	@Override
	public RefreshToken save(RefreshToken refreshToken) {
		REFRESH_TOKENS.put(refreshToken.getToken(), refreshToken);
		return refreshToken;
	}

	@Override
	public void delete(String token) {
		REFRESH_TOKENS.remove(token);
	}

	@Override
	public RefreshToken findRefreshTokenByToken(String token) {
		return REFRESH_TOKENS.get(token);
	}

}
