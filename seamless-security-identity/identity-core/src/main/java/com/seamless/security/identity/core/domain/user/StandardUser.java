package com.seamless.security.identity.core.domain.user;

import java.util.Collection;
import java.util.function.Function;

import lombok.Getter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.Assert;

/**
 * 标准用户
 *
 * @author William Qin
 **/
@Getter
@ToString(callSuper = true)
public class StandardUser extends BaseUser {

	private static final long serialVersionUID = 4671368444152995825L;

	private String password;

	public StandardUser(String username, String password, Collection<? extends GrantedAuthority> authorities) {
		super(username, authorities);
		this.password = password;
	}

	public StandardUser(String username, String password, boolean accountNonExpired, boolean accountNonLocked,
			boolean credentialsNonExpired, boolean enabled, Collection<? extends GrantedAuthority> authorities) {
		super(username, accountNonExpired, accountNonLocked, credentialsNonExpired, enabled, authorities);
		this.password = password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	@Override
	public void eraseCredentials() {
		this.password = null;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj instanceof StandardUser user) {
			return this.username.equals(user.getUsername());
		}
		else {
			return false;
		}
	}

	@Override
	public int hashCode() {
		return this.username.hashCode();
	}

	public static Builder withUsername(String username) {
		return builder().username(username);
	}

	public static Builder withUserDetails(UserDetails userDetails) {
		return withUsername(userDetails.getUsername()).password(userDetails.getPassword())
			.disabled(!userDetails.isEnabled())
			.accountExpired(!userDetails.isAccountNonExpired())
			.accountLocked(!userDetails.isAccountNonLocked())
			.credentialsExpired(!userDetails.isCredentialsNonExpired());
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder extends UserBuilder<Builder> {

		private String password;

		private Function<String, String> passwordEncoder = password -> password;

		public Builder passwordEncoder(Function<String, String> encoder) {
			Assert.notNull(encoder, "encoder cannot be null");
			this.passwordEncoder = encoder;
			return this;
		}

		public Builder password(String password) {
			this.password = password;
			return this;
		}

		@Override
		public StandardUser build() {
			String encodedPassword = this.passwordEncoder.apply(this.password);
			StandardUser user = new StandardUser(username, encodedPassword, !accountExpired, !accountLocked,
					!credentialsExpired, !disabled, authorities);
			if (!attributes.isEmpty()) {
				user.attributes.putAll(attributes);
			}
			return user;
		}

	}

}
