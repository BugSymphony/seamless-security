package com.seamless.security.identity.auth.domain.user;

import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.Assert;

import com.seamless.security.identity.auth.domain.permission.Permission;
import com.seamless.security.identity.auth.support.constants.SecurityConstants;

/**
 * 角色
 *
 * @author William Qin
 **/
@Getter
@Setter
public class Role implements GrantedAuthority, Serializable {

	private static final long serialVersionUID = -5832867300713568719L;

	public static final String ROLE_PREFIX = SecurityConstants.AUTHORITY_ROLE_PREFIX;

	private final String code;

	private String name;

	private Set<Permission> permissions;

	public Role(String code) {
		this(code, code);
	}

	public Role(String code, String name) {
		Assert.hasText(code, "A role must have a code");
		Assert.isTrue(!SecurityConstants.AUTHORITY_ILLEGAL_PREFIX.stream().anyMatch(code::startsWith), () -> {
			return code + " cannot start with " + SecurityConstants.AUTHORITY_ILLEGAL_PREFIX
					+ "(it is automatically added)";
		});
		this.code = code;
		this.name = name;
	}

	@Override
	public String getAuthority() {
		return ROLE_PREFIX + code;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		Role role = (Role) o;
		return Objects.equals(code, role.code);
	}

	@Override
	public int hashCode() {
		return code.hashCode();
	}

	public static Role fromAuthority(String authority) {
		Assert.hasText(authority, "A role authority cannot be empty.");
		if (authority.startsWith(ROLE_PREFIX)) {
			return new Role(authority.substring(ROLE_PREFIX.length()));
		}
		return new Role(authority);
	}

}
