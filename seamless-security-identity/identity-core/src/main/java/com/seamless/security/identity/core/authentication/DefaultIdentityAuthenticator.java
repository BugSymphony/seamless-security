package com.seamless.security.identity.core.authentication;

import java.time.Duration;
import java.util.List;

import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.core.credential.Credential;
import com.seamless.security.identity.core.exception.AuthenticationException;

/**
 * 默认身份认证器
 *
 * @author William Qin
 **/
public class DefaultIdentityAuthenticator implements IdentityAuthenticator {

	private final List<AuthenticationClient<? extends Credential>> authenticationClients;

	private final List<IdentityConverter<? extends Identity>> identityConverters;

	private final AuthenticationSnapshotCache snapshotCache;

	public DefaultIdentityAuthenticator(List<AuthenticationClient<? extends Credential>> authenticationClients,
			List<IdentityConverter<? extends Identity>> identityConverters, AuthenticationSnapshotCache snapshotCache) {

		if (authenticationClients == null || authenticationClients.isEmpty()) {
			throw new IllegalArgumentException("authenticationClients must not be empty");
		}
		if (identityConverters == null || identityConverters.isEmpty()) {
			throw new IllegalArgumentException("identityConverters must not be empty");
		}

		this.authenticationClients = authenticationClients;
		this.identityConverters = identityConverters;
		this.snapshotCache = snapshotCache == null ? AuthenticationSnapshotCache.noop() : snapshotCache;
	}

	@Override
	@SuppressWarnings("unchecked")
	public Identity authenticate(AuthenticationRequest<? extends Credential> request) throws AuthenticationException {
		AuthenticationOptions options = request.options() != null ? request.options()
				: AuthenticationOptions.defaults();

		String cacheKey = buildCacheKey(request);

		// 先查缓存
		if (options.isCacheEnabled() && !options.isForceRefresh()) {

			AuthenticationSnapshot snapshot = snapshotCache.get(cacheKey);
			if (snapshot != null && !snapshot.isExpired()) {
				return resolveIdentity(snapshot);
			}
		}

		// 选择支持的认证客户端
		AuthenticationClient client = findSupportingClient(request);

		if (client == null) {
			throw new AuthenticationException("No suitable AuthenticationClient found.");
		}

		// 调用认证中心
		AuthenticationSnapshot snapshot = client.authenticate(request);

		// 转换为 Identity
		Identity identity = resolveIdentity(snapshot);

		// 写入缓存
		if (options.isCacheEnabled()) {

			Duration ttl = options.getTtl() != null ? options.getTtl() : Duration.ofMinutes(30L);

			snapshotCache.put(cacheKey, snapshot, ttl);
		}

		return identity;
	}

	protected Identity resolveIdentity(AuthenticationSnapshot snapshot) {
		IdentityConverter identityConverter = identityConverters.stream()
			.filter(c -> c.supports(snapshot))
			.findFirst()
			.orElse(null);

		if (identityConverter == null) {
			throw new AuthenticationException("No suitable IdentityConverter found.");
		}

		return identityConverter.convert(snapshot);
	}

	protected AuthenticationClient findSupportingClient(AuthenticationRequest<? extends Credential> request) {
		return authenticationClients.stream().filter(c -> c.supports(request)).findFirst().orElse(null);
	}

	protected String buildCacheKey(AuthenticationRequest<?> request) {
		return request.profile().id() + "::" + request.credential().id();
	}

}
