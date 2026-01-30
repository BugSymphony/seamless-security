package com.seamless.security.identity.core.domain.user;

import java.io.Serializable;
import java.util.*;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.Assert;

/**
 * @author William Qin
 **/
@Getter
@ToString
public abstract class BaseUser implements UserDetails, CredentialsContainer {

	private static final long serialVersionUID = -4795578549902104673L;

	protected final String username;

	protected final boolean accountNonExpired;

	protected final boolean accountNonLocked;

	protected final boolean credentialsNonExpired;

	protected final boolean enabled;

	protected final Map<String, Object> attributes;

	@Setter
	protected Set<GrantedAuthority> authorities;

	@Setter
	protected Set<Role> roles;

	public BaseUser(String username, Collection<? extends GrantedAuthority> authorities) {
		this(username, true, true, true, true, authorities);
	}

	public BaseUser(String username, boolean accountNonExpired, boolean accountNonLocked, boolean credentialsNonExpired,
			boolean enabled, Collection<? extends GrantedAuthority> authorities) {
		this.username = username;
		this.accountNonExpired = accountNonExpired;
		this.accountNonLocked = accountNonLocked;
		this.credentialsNonExpired = credentialsNonExpired;
		this.enabled = enabled;
		this.authorities = Collections.unmodifiableSet(sortAuthorities(authorities));
		this.attributes = new HashMap<>();
	}

	public Set<GrantedAuthority> getAuthorities() {
		return authorities;
	}

	private static SortedSet<GrantedAuthority> sortAuthorities(Collection<? extends GrantedAuthority> authorities) {
		Assert.notNull(authorities, "Cannot pass a null GrantedAuthority collection");
		SortedSet<GrantedAuthority> sortedAuthorities = new TreeSet(new AuthorityComparator());
		for (GrantedAuthority grantedAuthority : authorities) {
			sortedAuthorities.add(grantedAuthority);
		}

		return sortedAuthorities;
	}

	public void addAttribute(String key, Object value) {
		this.attributes.put(key, value);
	}

	public void removeAttribute(String key) {
		if (this.attributes.containsKey(key)) {
			this.attributes.remove(key);
		}
	}

	private static class AuthorityComparator implements Comparator<GrantedAuthority>, Serializable {

		private static final long serialVersionUID = 8327842265273756805L;

		public int compare(GrantedAuthority g1, GrantedAuthority g2) {
			if (g2.getAuthority() == null) {
				return -1;
			}
			else {
				return g1.getAuthority() == null ? 1 : g1.getAuthority().compareTo(g2.getAuthority());
			}
		}

	}

	public static abstract class UserBuilder<T extends UserBuilder> {

		protected String username;

		protected Set<Role> roles;

		protected List<GrantedAuthority> authorities = new ArrayList();

		protected boolean accountExpired;

		protected boolean accountLocked;

		protected boolean credentialsExpired;

		protected boolean disabled;

		protected Map<String, Object> attributes = new HashMap<>();

		public T username(String username) {
			this.username = username;
			return (T) this;
		}

		public T roles(Role... roles) {
			Assert.notNull(roles, "roles cannot be null");
			return roles(Set.of(roles));
		}

		public T roles(Set<Role> roles) {
			Assert.notNull(roles, "roles cannot be null");
			this.roles = roles;
			Set<GrantedAuthority> grantedAuthorities = new HashSet();
			for (Role role : roles) {
				grantedAuthorities.add(role);
				Optional.ofNullable(role.getPermissions()).ifPresent(grantedAuthorities::addAll);
			}
			authorities(grantedAuthorities);
			return (T) this;
		}

		public T authorities(GrantedAuthority... authorities) {
			Assert.notNull(authorities, "authorities cannot be null");
			authorities(Arrays.asList(authorities));
			return (T) this;
		}

		public T authorities(String... authorities) {
			Assert.notNull(authorities, "authorities cannot be null");
			authorities(AuthorityUtils.createAuthorityList(authorities));
			return (T) this;
		}

		public T authorities(Collection<? extends GrantedAuthority> authorities) {
			Assert.notNull(authorities, "authorities cannot be null");
			this.authorities = new ArrayList(authorities);
			return (T) this;
		}

		public T accountExpired(boolean accountExpired) {
			this.accountExpired = accountExpired;
			return (T) this;
		}

		public T accountLocked(boolean accountLocked) {
			this.accountLocked = accountLocked;
			return (T) this;
		}

		public T credentialsExpired(boolean credentialsExpired) {
			this.credentialsExpired = credentialsExpired;
			return (T) this;
		}

		public T disabled(boolean disabled) {
			this.disabled = disabled;
			return (T) this;
		}

		public T attributes(Map<String, Object> attributes) {
			Assert.notNull(attributes, "attributes cannot be null");
			this.attributes = attributes;
			return (T) this;
		}

		public T addAttribute(String key, Object value) {
			this.attributes.put(key, value);
			return (T) this;
		}

		public abstract BaseUser build();

	}

}
