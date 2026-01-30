package com.seamless.security.identity.core.domain.user;

import java.util.Collection;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.seamless.security.identity.core.domain.token.JwtTokenCredential;

/**
 * 机器人用户
 *
 * @author William Qin
 **/
@Getter
@ToString(callSuper = true)
public class BotUser extends BaseUser {

	private static final long serialVersionUID = -621661309671194473L;

	@Setter
	private JwtTokenCredential credential;

	private String owner;

	public BotUser(String username, JwtTokenCredential credential, String owner,
			Collection<? extends GrantedAuthority> authorities) {
		super(username, authorities);
		this.credential = credential;
		this.owner = owner;
	}

	public BotUser(String username, JwtTokenCredential credential, String owner, boolean accountNonExpired,
			boolean accountNonLocked, boolean credentialsNonExpired, boolean enabled,
			Collection<? extends GrantedAuthority> authorities) {
		super(username, accountNonExpired, accountNonLocked, credentialsNonExpired, enabled, authorities);
		this.credential = credential;
		this.owner = owner;
	}

	@Override
	public void eraseCredentials() {
		credential = null;
	}

	@JsonIgnore
	@Override
	public String getPassword() {
		return credential == null ? null : credential.getToken();
	}

	@Override
	public String getUsername() {
		return username;
	}

	public static Builder withUsername(String username) {
		return new Builder().username(username);
	}

	public static Builder withUserDetails(UserDetails userDetails) {
		JwtTokenCredential credential = JwtTokenCredential.builder().token(userDetails.getPassword()).build();
		return withUsername(userDetails.getUsername()).credential(credential)
			.disabled(!userDetails.isEnabled())
			.accountExpired(!userDetails.isAccountNonExpired())
			.accountLocked(!userDetails.isAccountNonLocked())
			.credentialsExpired(!userDetails.isCredentialsNonExpired());
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder extends UserBuilder<Builder> {

		private JwtTokenCredential credential;

		private String owner;

		public Builder credential(JwtTokenCredential credential) {
			this.credential = credential;
			return this;
		}

		public Builder owner(String owner) {
			this.owner = owner;
			return this;
		}

		@Override
		public BotUser build() {
			return new BotUser(username, credential, owner, !accountExpired, !accountLocked, !credentialsExpired,
					!disabled, authorities);
		}

	}

}
