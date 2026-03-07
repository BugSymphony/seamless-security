package com.seamless.security.identity.core.authentication;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.seamless.security.identity.core.credential.Credential;

/**
 * 默认认证请求
 *
 * @author William Qin
 **/
public record DefaultAuthenticationRequest<C extends Credential>(
		/**
		 * 凭证
		 */
		C credential,

		/**
		 * 认证中心配置
		 */
		AuthenticationProfile profile,

		/**
		 * 认证选项
		 */
		AuthenticationOptions options,

		/**
		 * 认证属性
		 */
		Map<String, Object> attributes) implements AuthenticationRequest<C> {

	public DefaultAuthenticationRequest {
		Objects.requireNonNull(credential);
		Objects.requireNonNull(profile);

		options = options == null ? AuthenticationOptions.defaults() : options;
		attributes = attributes == null ? Collections.emptyMap() : Map.copyOf(attributes);
	}

	public static <C extends Credential> Builder<C> builder() {
		return new Builder<>();
	}

	public static class Builder<C extends Credential> {

		private C credential;

		private AuthenticationProfile profile;

		private AuthenticationOptions options;

		private Map<String, Object> attributes = new HashMap<>();

		public Builder<C> credential(C credential) {
			this.credential = credential;
			return this;
		}

		public Builder<C> profile(AuthenticationProfile profile) {
			this.profile = profile;
			return this;
		}

		public Builder<C> options(AuthenticationOptions options) {
			this.options = options;
			return this;
		}

		public Builder<C> attribute(String key, Object value) {
			this.attributes.put(key, value);
			return this;
		}

		public DefaultAuthenticationRequest<C> build() {
			return new DefaultAuthenticationRequest<>(credential, profile, options, attributes);
		}

	}
}
