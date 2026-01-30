package com.seamless.security.identity.core.authentication;

import java.util.Collection;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;

import com.seamless.security.identity.core.domain.user.BaseUser;

/**
 * 统一认证对象结果
 *
 * @author William Qin
 **/
public class UnifiedAuthentication extends AbstractAuthenticationToken {

	private BaseUser user;

	public UnifiedAuthentication(BaseUser user) {
		super(AuthorityUtils.NO_AUTHORITIES);
		this.user = user;
	}

	public UnifiedAuthentication(BaseUser user, Collection<? extends GrantedAuthority> authorities) {
		super(authorities);
		this.user = user;
		setAuthenticated(true);
	}

	public static UnifiedAuthentication unauthenticated(BaseUser user) {
		return new UnifiedAuthentication(user);
	}

	public static UnifiedAuthentication authenticated(BaseUser user,
			Collection<? extends GrantedAuthority> authorities) {
		return new UnifiedAuthentication(user, authorities);
	}

	@Override
	public Object getCredentials() {
		return null;
	}

	@Override
	public Object getPrincipal() {
		return user;
	}

	public BaseUser getUser() {
		return user;
	}

	public void setUser(BaseUser user) {
		this.user = user;
	}

}
